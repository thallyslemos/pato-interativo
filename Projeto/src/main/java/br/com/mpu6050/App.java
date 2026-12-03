package br.com.mpu6050;

import com.fazecast.jSerialComm.SerialPort;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public final class App extends JFrame {
    private record Received(Protocol.Packet packet, long nanos) {}
    private final JComboBox<String> ports=new JComboBox<>();
    private final JButton refresh=new JButton("Atualizar portas"), connect=new JButton("Conectar"), disconnect=new JButton("Desconectar");
    private final JCheckBox demo=new JCheckBox("Demonstração"), invertPitch=new JCheckBox("Inverter pitch"), invertRoll=new JCheckBox("Inverter roll");
    private final JLabel status=new JLabel("Desconectado"), stats=new JLabel(" "), temperature=new JLabel("Temperatura: —"), angles=new JLabel("Pitch: —   Roll: —"), values=new JLabel(" ");
    private final Plot acceleration=new Plot("Aceleração · m/s²"), rotation=new Plot("Ângulos · °"), velocity=new Plot("Velocidade angular · °/s");
    private final Horizon horizon=new Horizon();
    private final Heading heading=new Heading();
    private final JButton zeroHeading=new JButton("Zerar proa");
    private final ArrayBlockingQueue<Received> queue=new ArrayBlockingQueue<>(4096);
    private final AtomicLong rejected=new AtomicLong(), dropped=new AtomicLong();
    private final ExecutorService worker=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"serial-reader");t.setDaemon(true);return t;});
    private SerialSession session;
    private boolean active, scanning, closing;
    private long origin=System.nanoTime(), lastAngle, lastPacket;
    private double targetPitch,targetRoll;
    private final javax.swing.Timer timer;
    private Protocol.Packet latestTemp;
    private long tempTime;

    public App() {
        super("MPU6050 · Monitor serial, atitude e proa");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        JPanel toolbar=new JPanel(new FlowLayout(FlowLayout.LEFT));
        ports.setPreferredSize(new Dimension(140,28));
        for(Component c:new Component[]{new JLabel("Porta:"),ports,refresh,connect,disconnect,demo})toolbar.add(c);
        JPanel charts=new JPanel(new GridLayout(3,1,0,8));charts.add(acceleration);charts.add(rotation);charts.add(velocity);
        JPanel right=new JPanel(new BorderLayout());JPanel instruments=new JPanel(new GridLayout(1,2,8,0));instruments.add(horizon);instruments.add(heading);right.add(instruments,BorderLayout.CENTER);
        JPanel info=new JPanel();info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
        for(Component c:new Component[]{angles,temperature,zeroHeading,new JLabel("Proa relativa · sujeita a deriva · sem norte magnético"),invertPitch,invertRoll,new JLabel("Pitch = ANG Y · Roll = ANG X"),new JLabel("Escala visual: ±90° de pitch")})info.add(c);
        right.add(info,BorderLayout.SOUTH);
        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,charts,right);split.setResizeWeight(.48);
        JPanel footer=new JPanel(new GridLayout(3,1));footer.add(status);footer.add(values);footer.add(stats);
        add(toolbar,BorderLayout.NORTH);add(split,BorderLayout.CENTER);add(footer,BorderLayout.SOUTH);
        zeroHeading.addActionListener(e->{heading.model.zero();heading.repaint();});refresh.addActionListener(e->scan());connect.addActionListener(e->start());disconnect.addActionListener(e->stop());demo.addActionListener(e->buttons());
        addWindowListener(new WindowAdapter(){@Override public void windowClosing(WindowEvent e){closing=true;timer.stop();if(session!=null)session.stop();worker.shutdown();dispose();}});
        timer=new javax.swing.Timer(33,e->tick());timer.start();
        setSize(1440,780);setMinimumSize(new Dimension(1200,650));setLocationRelativeTo(null);buttons();scan();
    }
    private void buttons(){connect.setEnabled(!active&&!scanning&&(demo.isSelected()||ports.getItemCount()>0));disconnect.setEnabled(active);ports.setEnabled(!active&&!scanning&&!demo.isSelected());refresh.setEnabled(!active&&!scanning);demo.setEnabled(!active);}
    private void scan(){
        scanning=true;buttons();status.setText("Procurando portas...");
        new SwingWorker<SerialPort[],Void>(){
            @Override protected SerialPort[] doInBackground(){return SerialPort.getCommPorts();}
            @Override protected void done(){
                try{Object selected=ports.getSelectedItem();ports.removeAllItems();for(SerialPort p:get())ports.addItem(p.getSystemPortName());if(selected!=null)ports.setSelectedItem(selected);status.setText(ports.getItemCount()==0?"Nenhuma porta encontrada. Conecte o Arduino ou use Demonstração.":"Selecione a porta e conecte.");}
                catch(Exception ex){status.setText("Erro ao listar portas: "+ex.getMessage());}
                finally{scanning=false;buttons();}
            }
        }.execute();
    }
    private void start(){
        heading.model.reset();heading.valid=false;zeroHeading.setEnabled(false);queue.clear();rejected.set(0);dropped.set(0);acceleration.clear();rotation.clear();velocity.clear();lastAngle=lastPacket=tempTime=0;latestTemp=null;origin=System.nanoTime();targetPitch=targetRoll=horizon.pitch=horizon.roll=0;
        active=true;buttons();
        if(demo.isSelected()){status.setText("Demonstração · dados sintéticos");return;}
        session=new SerialSession();SerialSession current=session;String port=(String)ports.getSelectedItem();
        status.setText("Abrindo "+port+"...");
        worker.submit(()->current.run(port,this::receive,s->SwingUtilities.invokeLater(()->{if(!closing)status.setText(s);}),()->SwingUtilities.invokeLater(()->{if(!closing){active=false;session=null;buttons();}})));
    }
    private void stop(){if(session!=null){disconnect.setEnabled(false);status.setText("Desconectando...");session.stop();}else{active=false;status.setText("Desconectado");buttons();}}
    private void receive(String line){
        var p=Protocol.parse(line);
        if(p.isEmpty()){if(!line.isBlank())rejected.incrementAndGet();return;}
        Received r=new Received(p.get(),System.nanoTime());
        if(!queue.offer(r)){queue.poll();dropped.incrementAndGet();queue.offer(r);}
    }
    private void tick(){
        long now=System.nanoTime();double elapsed=(now-origin)/1e9;
        if(active&&demo.isSelected()){
            receive(String.format(Locale.ROOT,"ACE(%.4f,%.4f,9.80665)",Math.sin(elapsed),Math.cos(elapsed)));
            receive(String.format(Locale.ROOT,"ANG(%.4f,%.4f,%.4f)",35*Math.sin(elapsed*.5),20*Math.sin(elapsed*.7),elapsed*3));
            receive(String.format(Locale.ROOT,"VEL(%.4f,%.4f,0)",Math.sin(elapsed*.4),Math.cos(elapsed*.4)));
            receive("TMP(26.5ºC)");
        }
        Received r;
        while((r=queue.poll())!=null){
            var p=r.packet;lastPacket=r.nanos;double t=(r.nanos-origin)/1e9;
            switch(p.kind()){
                case ACE->acceleration.add(t,p);
                case VEL->velocity.add(t,p);
                case ANG->{rotation.add(t,p);heading.model.accept(p.z());targetPitch=p.y();targetRoll=p.x();lastAngle=r.nanos;values.setText(String.format(Locale.ROOT,"ANG X: %.2f°   Y: %.2f°   Z: %.2f°",p.x(),p.y(),p.z()));}
                case TMP->{latestTemp=p;tempTime=r.nanos;}
            }
        }
        double pitch=targetPitch*(invertPitch.isSelected()?-1:1), roll=targetRoll*(invertRoll.isSelected()?-1:1);
        horizon.pitch+=(pitch-horizon.pitch)*.22;
        horizon.roll+=Math.IEEEremainder(roll-horizon.roll,360)*.22;horizon.roll=Math.IEEEremainder(horizon.roll,360);
        horizon.valid=active&&lastAngle!=0&&now-lastAngle<2_000_000_000L;
        heading.valid=horizon.valid;heading.model.animate();zeroHeading.setEnabled(heading.valid);
        angles.setText(String.format(Locale.ROOT,"Pitch: %.1f°   Roll: %.1f°",pitch,Math.IEEEremainder(roll,360)));
        temperature.setText(latestTemp==null?"Temperatura: —":String.format(Locale.ROOT,"Temperatura: %.2f °C%s",latestTemp.x(),(!active||now-tempTime>2_000_000_000L)?" · sem atualização":""));
        stats.setText("Linhas ignoradas: "+rejected.get()+" · Pacotes descartados por sobrecarga: "+dropped.get()+(active&&(lastPacket==0||now-lastPacket>2_000_000_000L)?" · Aguardando dados válidos...":""));
        acceleration.repaint();rotation.repaint();velocity.repaint();horizon.repaint();heading.repaint();
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}new App().setVisible(true);});}
}

