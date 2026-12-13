package br.com.mpu6050;

import com.fazecast.jSerialComm.SerialPort;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.Preferences;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class DuckApp extends JFrame {
    private static final Color INK = new Color(0x163832);
    private static final Color MUTED = new Color(0x41625A);
    private static final Color PAPER = new Color(0xEDF3EC);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEAL = new Color(0x086458);
    private static final Color RED = new Color(0xA12D36);
    private static final Locale PT = Locale.forLanguageTag("pt-BR");
    private static final long STALE_NANOS = 2_000_000_000L;

    private record Angle(Protocol.Packet packet, long receivedAt) {}

    private final DuckModel model;
    private final DuckView view;
    private final JComboBox<String> ports = new JComboBox<>();
    private final JButton refresh = button("Atualizar portas");
    private final JButton connect = button("Conectar USB");
    private final JButton disconnect = button("Desconectar");
    private final JButton zero = button("Definir posição neutra");
    private final JButton center = button("Centralizar");
    private final JButton demo = button("Iniciar simulação");
    private final JButton manual = button("Controle manual");
    private final JButton stopRoutine = button("Parar", Symbol.STOP);
    private final JButton capture = button("Capturar posição", Symbol.ADD);
    private final JButton undo = button("Desfazer");
    private final JButton save = button("Salvar rotina");
    private final JButton cancel = button("Cancelar");
    private final JButton[] edit = {button("Editar olhar"), button("Editar batida")};
    private final JButton[] play = {button(DuckModel.NAMES.get(0), Symbol.PLAY),
            button(DuckModel.NAMES.get(1), Symbol.PLAY)};
    private final JLabel usbStatus = label("", 13, true);
    private final JLabel status = label("", 15, true);
    private final JLabel detail = label("", 13, false);
    private final JLabel head = label("", 26, true);
    private final JLabel wing = label("", 26, true);
    private final JLabel hint = label("", 13, false);
    private final JLabel editorTitle = label("", 15, true);
    private final DefaultListModel<String> pointLabels = new DefaultListModel<>();
    private final JList<String> pointList = new JList<>(pointLabels);
    private final JPanel editor = panel(WHITE, new BorderLayout(8, 7));
    private final JPanel routineSummary = panel(WHITE, new GridLayout(2, 1, 0, 13));
    private final JLabel[] counts = {label("", 13, false), label("", 13, false)};
    private final ArrayList<DuckModel.Pose> points = new ArrayList<>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "mpu6050-serial");
        thread.setDaemon(true);
        return thread;
    });
    private final AtomicReference<Angle> inbound = new AtomicReference<>();
    private final Preferences preferences;
    private final Timer timer;

    private SerialSession session;
    private Angle sample;
    private boolean demoActive, sensorOpen, useSensor, scanning, closing, releasing;
    private String initialPort;
    private long demoStart;
    private long connectedAt;
    private boolean waitingReported;
    private int editing = -1;
    private int running = -1;

    private DuckApp(boolean wingEnabled, String initialPort) {
        super("Pato Interativo  |  IFBA");
        this.initialPort = initialPort;
        model = new DuckModel(wingEnabled);
        view = new DuckView(wingEnabled, this::move);
        preferences = preferences(wingEnabled);
        loadRoutines();
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setContentPane(layoutContent());
        bindActions();
        refreshView();
        announce("Controle manual", "Arraste no visor ou clique e use as setas.");
        timer = new Timer(25, event -> tick());
        timer.start();
        setMinimumSize(new Dimension(1040, 680));
        setSize(1160, 755);
        setLocationRelativeTo(null);
        scanPorts();
    }

    private JPanel layoutContent() {
        JPanel root = panel(PAPER, new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(20, 22, 18, 22));
        JPanel header = panel(PAPER, new BorderLayout(10, 0));
        JPanel titles = panel(PAPER, new GridLayout(2, 1, 0, 1));
        JLabel title = label("Pato Interativo", 30, true);
        titles.add(title);
        titles.add(label(model.wingEnabled() ? "Etapa 3   /   Cabeça e asa"
                                       : "Etapa 2   /   Cabeça", 14, false));
        header.add(titles, BorderLayout.WEST);
        JPanel connection = panel(PAPER, new FlowLayout(FlowLayout.RIGHT, 7, 8));
        JLabel usb = label("Porta USB", 13, true);
        usb.setLabelFor(ports);
        ports.setPreferredSize(new Dimension(94, 34));
        for (Component component : new Component[] {usb, ports, refresh, connect, disconnect}) {
            connection.add(component);
        }
        JPanel portArea = panel(PAPER, new BorderLayout());
        usbStatus.setHorizontalAlignment(SwingConstants.RIGHT);
        usbStatus.setBorder(new EmptyBorder(0, 0, 0, 7));
        portArea.add(connection, BorderLayout.NORTH);
        portArea.add(usbStatus, BorderLayout.SOUTH);
        header.add(portArea, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel cockpit = panel(WHITE, new BorderLayout(0, 10));
        cockpit.setBorder(new EmptyBorder(15, 15, 14, 15));
        JPanel cockpitHeader = panel(WHITE, new BorderLayout());
        cockpitHeader.add(label("Pato virtual", 21, true), BorderLayout.WEST);
        cockpit.add(cockpitHeader, BorderLayout.NORTH);
        cockpit.add(view, BorderLayout.CENTER);
        JPanel cockpitFooter = panel(WHITE, new BorderLayout(0, 9));
        JPanel readings = panel(WHITE, new GridLayout(1, 2, 16, 0));
        readings.add(reading("Cabeça  /  ANG X", head));
        readings.add(reading(model.wingEnabled() ? "Asa  /  ANG Y" : "Asa  /  etapa 3", wing));
        cockpitFooter.add(readings, BorderLayout.CENTER);
        cockpitFooter.add(hint, BorderLayout.SOUTH);
        cockpit.add(cockpitFooter, BorderLayout.SOUTH);

        JPanel sidebar = panel(PAPER, new BorderLayout(0, 12));
        sidebar.setPreferredSize(new Dimension(348, 1));
        JPanel source = panel(WHITE, new BorderLayout(0, 10));
        source.setBorder(new EmptyBorder(13, 14, 14, 14));
        JPanel statusPanel = panel(WHITE, new GridLayout(2, 1, 0, 4));
        statusPanel.add(status);
        statusPanel.add(detail);
        source.add(statusPanel, BorderLayout.NORTH);
        JPanel sources = panel(WHITE, new GridLayout(3, 2, 6, 6));
        sources.add(manual);
        sources.add(demo);
        sources.add(zero);
        sources.add(center);
        sources.add(stopRoutine);
        sources.add(panel(WHITE, new BorderLayout()));
        source.add(sources, BorderLayout.CENTER);
        sidebar.add(source, BorderLayout.NORTH);
        sidebar.add(routinePanel(), BorderLayout.CENTER);

        JPanel content = panel(PAPER, new BorderLayout(14, 0));
        content.add(cockpit, BorderLayout.CENTER);
        content.add(sidebar, BorderLayout.EAST);
        root.add(content, BorderLayout.CENTER);
        root.add(label("IFBA Vitória da Conquista    /    Interface Homem-Máquina", 12, false), BorderLayout.SOUTH);

        for (JButton primary : new JButton[] {connect, save, play[0], play[1]}) {
            ((ActionButton) primary).accent(TEAL);
        }
        for (JButton destructive : new JButton[] {stopRoutine, cancel}) {
            ((ActionButton) destructive).accent(RED);
        }
        root.registerKeyboardAction(event -> stopOrCancel(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        return root;
    }

    private JPanel routinePanel() {
        JPanel section = panel(WHITE, new BorderLayout(0, 11));
        section.setBorder(new EmptyBorder(14, 14, 13, 14));
        section.add(label("Rotinas de movimento", 20, true), BorderLayout.NORTH);
        for (int slot = 0; slot < 2; slot++) {
            JPanel item = panel(PAPER, new BorderLayout(0, 9));
            item.setBorder(new EmptyBorder(10, 11, 10, 11));
            JPanel titles = panel(PAPER, new GridLayout(2, 1, 0, 4));
            titles.add(label(DuckModel.NAMES.get(slot), 15, true));
            titles.add(counts[slot]);
            item.add(titles, BorderLayout.NORTH);
            JPanel actions = panel(PAPER, new GridLayout(1, 2, 6, 0));
            actions.add(edit[slot]);
            actions.add(play[slot]);
            item.add(actions, BorderLayout.CENTER);
            routineSummary.add(item);
        }

        editor.add(editorTitle, BorderLayout.NORTH);
        pointList.setFocusable(false);
        pointList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pointList.setFixedCellHeight(24);
        pointList.getAccessibleContext().setAccessibleName("Posições capturadas");
        editor.add(new JScrollPane(pointList), BorderLayout.CENTER);
        JPanel editorActions = panel(WHITE, new GridLayout(2, 2, 6, 6));
        for (JButton button : new JButton[] {capture, undo, cancel, save}) editorActions.add(button);
        editor.add(editorActions, BorderLayout.SOUTH);

        JPanel area = panel(WHITE, new CardLayout());
        area.add(routineSummary, "list");
        area.add(editor, "edit");
        section.add(area, BorderLayout.CENTER);
        return section;
    }

    private void showEditor(boolean visible) {
        JPanel parent = (JPanel) editor.getParent();
        ((CardLayout) parent.getLayout()).show(parent, visible ? "edit" : "list");
    }

    private static JPanel reading(String caption, JLabel data) {
        JPanel box = panel(PAPER, new BorderLayout(0, 2));
        box.setBorder(new EmptyBorder(7, 12, 7, 12));
        box.add(label(caption, 12, false), BorderLayout.NORTH);
        box.add(data, BorderLayout.CENTER);
        return box;
    }

    private static JPanel panel(Color color, LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(color);
        return panel;
    }

    private static JLabel label(String text, int size, boolean strong) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", strong ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(strong ? INK : MUTED);
        return label;
    }

    private static JButton button(String title) {
        return button(title, null);
    }

    private static JButton button(String title, Symbol symbol) {
        JButton button = new ActionButton(title);
        if (symbol != null) {
            button.setIcon(symbol);
            button.setDisabledIcon(symbol);
        }
        return button;
    }

    private static final class ActionButton extends JButton {
        private Color active;

        ActionButton(String title) {
            super(title);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setMargin(new Insets(7, 5, 7, 5));
            setBackground(WHITE);
            setForeground(INK);
        }

        void accent(Color color) {
            active = color;
            setForeground(WHITE);
            setEnabled(isEnabled());
        }

        @Override public void setEnabled(boolean enabled) {
            super.setEnabled(enabled);
            if (active != null) setBackground(enabled ? active : new Color(0xDBE5E9));
        }
    }

    private enum Symbol implements Icon {
        PLAY, STOP, ADD;

        @Override public int getIconWidth() { return 10; }
        @Override public int getIconHeight() { return 10; }

        @Override public void paintIcon(Component component, Graphics canvas, int x, int y) {
            Graphics2D g = (Graphics2D) canvas.create();
            try {
                g.setColor(component.isEnabled() ? component.getForeground() : new Color(0x607781));
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                switch (this) {
                    case PLAY -> g.fillPolygon(new int[] {x + 2, x + 2, x + 9},
                                               new int[] {y, y + 10, y + 5}, 3);
                    case STOP -> g.fillRect(x + 1, y + 1, 8, 8);
                    case ADD -> {
                        g.fillRect(x + 1, y + 4, 8, 2);
                        g.fillRect(x + 4, y + 1, 2, 8);
                    }
                }
            } finally {
                g.dispose();
            }
        }
    }

    private void bindActions() {
        refresh.addActionListener(event -> scanPorts());
        connect.addActionListener(event -> startPort());
        disconnect.addActionListener(event -> {
            releasing = true;
            session.stop();
            announce("Desconectando USB", "Aguarde a liberação da porta.");
            refreshView();
        });
        zero.addActionListener(event -> setReference());
        center.addActionListener(event -> {
            model.stop();
            model.center();
            running = -1;
            demoActive = false;
            useSensor = false;
            announce("Pato centralizado", editing >= 0 ? "Capture o centro ou continue editando."
                    : "Use o controle manual ou defina o neutro.");
            refreshView();
        });
        demo.addActionListener(event -> toggleDemo());
        manual.addActionListener(event -> {
            demoActive = false;
            useSensor = false;
            announce("Controle manual", "Arraste no visor ou use as setas.");
            refreshView();
            view.requestFocusInWindow();
        });
        for (int slot = 0; slot < 2; slot++) {
            int index = slot;
            edit[slot].addActionListener(event -> startEditing(index));
            play[slot].addActionListener(event -> play(index));
        }
        capture.addActionListener(event -> {
            points.add(model.pose());
            refreshPoints();
            refreshView();
        });
        undo.addActionListener(event -> {
            points.remove(points.size() - 1);
            refreshPoints();
            refreshView();
        });
        save.addActionListener(event -> saveRoutine());
        cancel.addActionListener(event -> stopOrCancel());
        stopRoutine.addActionListener(event -> stopOrCancel());
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) {
                closing = true;
                timer.stop();
                if (session != null) session.stop();
                worker.shutdown();
                dispose();
            }
        });
    }

    private void scanPorts() {
        if (scanning || session != null) return;
        scanning = true;
        String selected = (String) ports.getSelectedItem();
        refreshView();
        new SwingWorker<SerialPort[], Void>() {
            @Override protected SerialPort[] doInBackground() { return SerialPort.getCommPorts(); }
            @Override protected void done() {
                if (closing) return;
                try {
                    String usb = null;
                    ports.removeAllItems();
                    for (SerialPort port : get()) {
                        String name = port.getSystemPortName();
                        ports.addItem(name);
                        if (usb == null && port.getDescriptivePortName().matches("(?i).*(usb|ch340|arduino).*")) {
                            usb = name;
                        }
                    }
                    if (selected != null) ports.setSelectedItem(selected);
                    else if (usb != null) ports.setSelectedItem(usb);
                    if (ports.getItemCount() == 0) announce("Nenhuma porta detectada", "Conecte o Nano e atualize as portas.");
                    if (initialPort != null) {
                        String requested = initialPort;
                        initialPort = null;
                        ports.setSelectedItem(requested);
                        if (requested.equals(ports.getSelectedItem())) startPort();
                        else announce("Porta indisponível", "Conecte o Nano e atualize as portas.");
                    }
                } catch (Exception error) {
                    announce("Falha ao listar portas", "Controle manual e simulação disponíveis.");
                } finally {
                    scanning = false;
                    refreshView();
                }
            }
        }.execute();
    }

    private void startPort() {
        var port = (String) ports.getSelectedItem();
        if (port == null || session != null) return;
        demoActive = false;
        useSensor = false;
        sample = null;
        inbound.set(null);
        waitingReported = false;
        model.beginSensorConnection();
        SerialSession current = new SerialSession();
        session = current;
        announce("Abrindo " + port, "Mantenha o sensor imóvel.");
        refreshView();
        worker.submit(() -> current.run(port, line -> Protocol.parse(line)
                .filter(packet -> packet.kind() == Protocol.Kind.ANG)
                .ifPresent(packet -> inbound.set(new Angle(packet, System.nanoTime()))),
                message -> SwingUtilities.invokeLater(() -> {
                    if (closing || current != session) return;
                    sensorOpen = message.startsWith("Conectado");
                    if (sensorOpen) {
                        connectedAt = System.nanoTime();
                        announce("USB conectado em " + port, "Aguarde a primeira leitura ANG.");
                    }
                    else if (message.startsWith("Erro")) {
                        announce("Falha na conexão USB", "Feche o Monitor Serial e confira a porta.");
                    } else announce("USB desconectado", "Controle manual disponível.");
                }),
                () -> SwingUtilities.invokeLater(() -> {
                    if (closing || current != session) return;
                    session = null;
                    releasing = false;
                    sensorOpen = false;
                    if (useSensor) model.center();
                    useSensor = false;
                    sample = null;
                    model.clearReference();
                    refreshView();
                })));
    }

    private boolean sampleIsRecent(long now) {
        return sensorOpen && sample != null && now - sample.receivedAt() < STALE_NANOS;
    }

    private void setReference() {
        if (!sampleIsRecent(System.nanoTime())) {
            announce("Sem leitura recente", "Confira o sensor e aguarde novos dados.");
            return;
        }
        model.zero(sample.packet());
        useSensor = true;
        announce("Controle pelo sensor", "Incline o sensor a partir da posição neutra.");
        refreshView();
    }

    private void toggleDemo() {
        demoActive = !demoActive;
        useSensor = false;
        demoStart = System.nanoTime();
        announce(demoActive ? "Simulação ativa" : "Controle manual",
                 demoActive ? "As posições da simulação são sintéticas." : "Arraste no visor ou use as setas.");
        refreshView();
    }

    private void tick() {
        long now = System.nanoTime();
        Angle next = inbound.getAndSet(null);
        if (next != null && session != null) {
            boolean hadRecentData = sampleIsRecent(now);
            sample = next;
            waitingReported = false;
            if (!hadRecentData && editing < 0 && !model.playing()) {
                announce("Dados do sensor disponíveis", "Defina a posição neutra para controlar o pato.");
            }
        }
        if (useSensor && !sampleIsRecent(now)) {
            useSensor = false;
            model.center();
            waitingReported = true;
            announce("Sinal do sensor interrompido", "Pato centralizado. Aguarde novas leituras.");
        } else if (sensorOpen && !waitingReported && !sampleIsRecent(now)
                && now - connectedAt > 6_000_000_000L && editing < 0 && !model.playing()) {
            waitingReported = true;
            announce("Sem ângulos do sensor", "Confira o firmware, o Arduino e o cabo.");
        }

        if (model.playing()) {
            int number = model.advance(now / 1_000_000L);
            int total = model.routine(running).size();
            if (!model.playing()) {
                announce("Rotina concluída", "O pato mantém a última posição.");
                running = -1;
            } else {
                announce(DuckModel.NAMES.get(running), "Posição " + number + " de " + total + "  /  Esc para parar");
            }
        } else if (demoActive) {
            double time = (now - demoStart) / 1e9;
            model.setPose(Math.sin(time * 1.15) * 33, Math.sin(time * .72) * 18);
        } else if (useSensor && next != null) {
            model.apply(next.packet());
        }
        refreshView();
    }

    private void move(double newHead, double newWing) {
        if (useSensor || demoActive || model.playing()) return;
        model.setPose(newHead, newWing);
        if (editing < 0 && status.getText().equals("Pato centralizado")) {
            announce("Controle manual", "Arraste a articulação ou use as setas.");
        }
        refreshView();
    }

    private void startEditing(int slot) {
        editing = slot;
        demoActive = false;
        useSensor = false;
        points.clear();
        editorTitle.setText("Editar " + DuckModel.NAMES.get(slot).toLowerCase(PT));
        refreshPoints();
        showEditor(true);
        announce("Edição da rotina", "Mova o pato e capture de 2 a 12 posições.");
        refreshView();
        view.requestFocusInWindow();
    }

    private void refreshPoints() {
        pointLabels.clear();
        for (DuckModel.Pose pose : points) {
            String value = format(pose.head());
            if (model.wingEnabled()) value += "  /  " + format(pose.wing());
            pointLabels.addElement((pointLabels.size() + 1) + ".  " + value);
        }
    }

    private void saveRoutine() {
        int slot = editing;
        model.save(slot, points);
        boolean persisted = persist(slot);
        finishEditing();
        announce("Rotina " + (slot + 1) + " salva", persisted
                ? "Use o botão da rotina para reproduzir."
                : "Rotina disponível durante esta sessão.");
    }

    private void finishEditing() {
        editing = -1;
        points.clear();
        showEditor(false);
        refreshView();
    }

    private void play(int slot) {
        demoActive = false;
        useSensor = false;
        model.center();
        running = slot;
        model.play(slot, System.nanoTime() / 1_000_000L);
        refreshView();
    }

    private void stopOrCancel() {
        if (model.playing()) {
            model.stop();
            running = -1;
            announce("Rotina interrompida", "O pato mantém a posição atual.");
        } else if (editing >= 0) {
            finishEditing();
            announce("Edição cancelada", "A versão salva continua disponível.");
        }
        refreshView();
    }

    private void refreshView() {
        boolean idle = editing < 0 && !model.playing();
        boolean hasPort = session != null;
        boolean manualActive = !useSensor && !demoActive && !model.playing();
        usbStatus.setText(!hasPort ? "USB desconectada"
                : releasing ? "Liberando a porta USB"
                : sampleIsRecent(System.nanoTime()) ? "USB recebendo dados do sensor"
                : sensorOpen ? "USB conectada, aguardando dados" : "Abrindo porta USB");
        ports.setEnabled(!hasPort && !scanning && idle);
        refresh.setEnabled(!hasPort && !scanning && idle);
        connect.setEnabled(!hasPort && !scanning && idle && ports.getSelectedItem() != null);
        disconnect.setEnabled(hasPort && !releasing);
        demo.setEnabled(!hasPort && idle);
        demo.setText(demoActive ? "Parar simulação" : "Iniciar simulação");
        manual.setEnabled(idle && !manualActive);
        zero.setEnabled(idle && !releasing && sampleIsRecent(System.nanoTime()));
        stopRoutine.setEnabled(model.playing());
        for (int slot = 0; slot < 2; slot++) {
            edit[slot].setEnabled(idle && model.available(slot));
            play[slot].setEnabled(idle && model.available(slot));
            int count = model.routine(slot).size();
            counts[slot].setText(model.available(slot)
                    ? count + " posições  /  " + String.format(PT, "%.2f s", count * DuckModel.MOVE_MS / 1000.0)
                    : "Disponível na etapa 3");
        }
        capture.setEnabled(editing >= 0 && points.size() < DuckModel.MAX_POINTS);
        undo.setEnabled(editing >= 0 && !points.isEmpty());
        save.setEnabled(editing >= 0 && points.size() >= 2);
        var pose = model.pose();
        head.setText(readout(pose.head(), "Esquerda", "Direita"));
        wing.setText(model.wingEnabled() ? readout(pose.wing(), "Baixo", "Cima") : "Bloqueada");
        hint.setText(manualActive
                ? model.wingEnabled() ? "Arraste a cabeça para os lados e a asa para cima ou para baixo."
                                      : "Arraste a cabeça para os lados ou use ← → após clicar no pato."
                : useSensor ? "Incline o sensor. Use Controle manual para voltar ao visor."
                : demoActive ? "Movimento simulado. Para mexer no pato, pare a simulação." : "Reprodução em andamento. Esc interrompe.");
        view.showPose(pose, manualActive);
    }

    private static String format(double angle) { return String.format(PT, "%+.1f°", angle); }

    private static String readout(double angle, String negative, String positive) {
        return (angle == 0 ? "Centro" : angle < 0 ? negative : positive) + "  " + format(angle);
    }

    private void announce(String title, String description) {
        status.setText(title);
        detail.setText(description);
    }

    private static Preferences preferences(boolean wingEnabled) {
        try {
            return Preferences.userRoot().node("br/edu/ifba/pato-interativo/etapa-" + (wingEnabled ? 3 : 2));
        } catch (SecurityException ignored) {
            return null;
        }
    }

    private void loadRoutines() {
        if (preferences == null) return;
        for (int slot = 0; slot < 2; slot++) {
            if (!model.available(slot)) continue;
            try {
                String data = preferences.get("rotina-" + slot, "");
                if (data.isBlank()) continue;
                var saved = new ArrayList<DuckModel.Pose>();
                for (String pair : data.split(";")) {
                    String[] fields = pair.split(",");
                    if (fields.length != 2) throw new IllegalArgumentException();
                    double x = Double.parseDouble(fields[0]);
                    double y = Double.parseDouble(fields[1]);
                    saved.add(new DuckModel.Pose(x, y));
                }
                model.save(slot, saved);
            } catch (IllegalArgumentException | SecurityException ignored) {
                // The bundled routine stays available if local preferences are invalid.
            }
        }
    }

    private boolean persist(int slot) {
        if (preferences == null) return false;
        String data = String.join(";", model.routine(slot).stream()
                .map(pose -> pose.head() + "," + pose.wing()).toList());
        try {
            preferences.put("rotina-" + slot, data);
            preferences.flush();
            return true;
        } catch (java.util.prefs.BackingStoreException | SecurityException error) {
            return false;
        }
    }

    public static void main(String[] args) {
        var options = java.util.Arrays.asList(args);
        if (options.contains("--diagnostico")) {
            App.main(new String[0]);
            return;
        }
        int portIndex = options.indexOf("--porta");
        String port = portIndex >= 0 && portIndex + 1 < args.length ? args[portIndex + 1] : null;
        SwingUtilities.invokeLater(() -> {
            UIManager.put("Button.disabledText", new Color(0x607781));
            new DuckApp(!options.contains("--fase2"), port).setVisible(true);
        });
    }
}
