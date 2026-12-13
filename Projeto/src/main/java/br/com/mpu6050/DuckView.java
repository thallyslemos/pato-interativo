package br.com.mpu6050;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.function.BiConsumer;
import javax.swing.*;

final class DuckView extends JPanel {
    private static final Color OUTLINE = new Color(0x613C24);
    private static final Color GOLD = new Color(0xFFD464);
    private static final Color LIGHT_GOLD = new Color(0xFFE18C);
    private static final Color ORANGE = new Color(0xE97F3D);
    private static final Color INK = new Color(0x23302B);
    private static final int SIDE = 600;
    private static final int HEIGHT = 350;
    private static final double HEAD_X = 296;
    private static final double HEAD_Y = 150;
    private static final int HEAD_OFFSET_X = 99;
    private static final double WING_X = 343;
    private static final double WING_Y = 221;
    private static final double WING_DRAW_X = 333;
    private static final double WING_SCALE = 1.12;

    private enum Part { HEAD, WING }

    private DuckModel.Pose pose = DuckModel.CENTER;
    private final boolean wingEnabled;
    private final BiConsumer<Double, Double> move;

    DuckView(boolean wingEnabled, BiConsumer<Double, Double> move) {
        this.wingEnabled = wingEnabled;
        this.move = move;
        setBackground(new Color(0xDCEFEB));
        setPreferredSize(new Dimension(650, 390));
        setMinimumSize(new Dimension(320, 235));
        setFocusable(true);
        getAccessibleContext().setAccessibleName("Área de manipulação do pato");
        getAccessibleContext().setAccessibleDescription("Arraste a cabeça na horizontal e, na etapa 3, a asa na vertical. "
                + "Use as setas depois de focar a área.");
        var mouse = new MouseAdapter() {
            private Part part;
            private Point anchor;
            private DuckModel.Pose original;

            @Override public void mousePressed(MouseEvent event) {
                if (!isEnabled() || !SwingUtilities.isLeftMouseButton(event)) return;
                requestFocusInWindow();
                part = hit(event.getPoint());
                anchor = event.getPoint();
                original = pose;
            }

            @Override public void mouseDragged(MouseEvent event) {
                if (!isEnabled() || part == null) return;
                double scale = scale();
                if (part == Part.HEAD) {
                    move.accept(original.head() + (event.getX() - anchor.x) * .45 / scale, pose.wing());
                } else {
                    move.accept(pose.head(), original.wing() - (event.getY() - anchor.y) * .5 / scale);
                }
            }

            @Override public void mouseReleased(MouseEvent event) { part = null; }
            @Override public void mouseMoved(MouseEvent event) {
                setCursor(Cursor.getPredefinedCursor(isEnabled() && hit(event.getPoint()) != null
                        ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent event) { repaint(); }
            @Override public void focusLost(FocusEvent event) { repaint(); }
        });
        key("LEFT", -3, 0);
        key("RIGHT", 3, 0);
        if (wingEnabled) {
            key("UP", 0, 3);
            key("DOWN", 0, -3);
        }
    }

    private double scale() { return Math.min(getWidth() / (double) SIDE, getHeight() / (double) HEIGHT); }

    private Part hit(Point point) {
        double scale = scale();
        if (scale <= 0) return null;
        double x = (point.x - (getWidth() - SIDE * scale) / 2) / scale;
        double y = (point.y - (getHeight() - HEIGHT * scale) / 2) / scale;
        if (wingEnabled) {
            var rotated = AffineTransform.getRotateInstance(Math.toRadians(-pose.wing()), WING_DRAW_X, WING_Y)
                    .transform(new Point2D.Double(x, y), null);
            var local = new Point2D.Double(
                    WING_X - (rotated.getX() - WING_DRAW_X) / WING_SCALE,
                    WING_Y + (rotated.getY() - WING_Y) / WING_SCALE);
            if (wing().contains(local) || local.distance(WING_X, WING_Y) < 24) return Part.WING;
        }
        return new Ellipse2D.Double(232, 79, 131, 129).contains(x - HEAD_OFFSET_X, y)
                ? Part.HEAD : null;
    }

    private void key(String key, int head, int wing) {
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(key), key);
        getActionMap().put(key, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                if (isEnabled()) move.accept(pose.head() + head, pose.wing() + wing);
            }
        });
    }

    void showPose(DuckModel.Pose value, boolean editable) {
        boolean changed = !pose.equals(value) || isEnabled() != editable;
        pose = value;
        setEnabled(editable);
        if (changed) repaint();
    }

    @Override protected void paintComponent(Graphics canvas) {
        super.paintComponent(canvas);
        Graphics2D g = (Graphics2D) canvas.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(0xE1F1E9), 0, getHeight(), new Color(0x9ACEC7)));
            g.fillRect(0, 0, getWidth(), getHeight());
            double scale = scale();
            g.translate((getWidth() - SIDE * scale) / 2, (getHeight() - HEIGHT * scale) / 2);
            g.scale(scale, scale);
            water(g);
            drawDuck(g);
            if (isEnabled()) guides(g);
        } finally {
            g.dispose();
        }
        if (hasFocus()) {
            Graphics2D focus = (Graphics2D) canvas.create();
            focus.setColor(new Color(0x075A51));
            focus.setStroke(new BasicStroke(3));
            focus.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
            focus.dispose();
        }
    }

    private static void water(Graphics2D g) {
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(0x7EB7AF));
        g.draw(new Ellipse2D.Double(127, 241, 344, 67));
        g.draw(new Ellipse2D.Double(161, 249, 278, 51));
        g.setColor(new Color(0x85BCB2));
        g.fill(new Ellipse2D.Double(185, 260, 230, 33));
        g.setColor(new Color(0xB9DFD1));
        g.fill(new Ellipse2D.Double(101, 261, 48, 9));
        g.fill(new Ellipse2D.Double(444, 273, 51, 9));
        g.fill(new Ellipse2D.Double(438, 290, 75, 9));
    }

    private void drawDuck(Graphics2D g) {
        Path2D body = new Path2D.Double();
        body.moveTo(201, 216);
        body.curveTo(177, 216, 167, 200, 160, 192);
        body.curveTo(157, 237, 185, 266, 211, 275);
        body.curveTo(254, 292, 342, 290, 388, 265);
        body.curveTo(443, 236, 414, 193, 363, 185);
        body.curveTo(313, 174, 259, 180, 230, 199);
        body.curveTo(220, 207, 210, 213, 201, 216);
        body.closePath();
        colored(g, body, GOLD);
        g.setColor(new Color(0xF3AD48));
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new QuadCurve2D.Double(217, 253, 268, 276, 318, 269));

        Graphics2D wingLayer = (Graphics2D) g.create();
        wingLayer.translate(WING_DRAW_X, WING_Y);
        wingLayer.rotate(Math.toRadians(pose.wing()));
        wingLayer.scale(-WING_SCALE, WING_SCALE);
        wingLayer.translate(-WING_X, -WING_Y);
        colored(wingLayer, wing(), new Color(0xF8B746));
        wingLayer.setColor(new Color(0xB46B31));
        wingLayer.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        wingLayer.draw(new QuadCurve2D.Double(359, 224, 375, 235, 392, 231));
        wingLayer.draw(new QuadCurve2D.Double(364, 231, 379, 241, 403, 237));
        wingLayer.dispose();
        Graphics2D headLayer = (Graphics2D) g.create();
        headLayer.translate(HEAD_OFFSET_X, 0);
        head(headLayer);
        headLayer.dispose();
    }

    private void head(Graphics2D g) {
        double offset = pose.head() / DuckModel.HEAD_LIMIT;
        double shift = 41 * offset;
        g.setPaint(new GradientPaint(268, 95, LIGHT_GOLD, 319, 200, GOLD));
        Shape circle = new Ellipse2D.Double(HEAD_X - 56 + shift * .15, HEAD_Y - 59, 112, 116);
        g.fill(circle);
        g.setColor(OUTLINE);
        g.setStroke(new BasicStroke(3.2f));
        g.draw(circle);
        double eyeShift = shift * .62;
        g.setColor(INK);
        g.fill(new Ellipse2D.Double(272 + eyeShift, 136, 9, 12));
        g.fill(new Ellipse2D.Double(309 + eyeShift, 136, 9, 12));
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(274 + eyeShift, 138, 3, 3));
        g.fill(new Ellipse2D.Double(311 + eyeShift, 138, 3, 3));
        double beakX = HEAD_X + shift;
        Path2D beak = new Path2D.Double();
        beak.moveTo(beakX - 25, 163);
        beak.curveTo(beakX - 18, 150, beakX + 19, 150, beakX + 27, 163);
        beak.curveTo(beakX + 18, 184, beakX - 17, 184, beakX - 25, 163);
        beak.closePath();
        colored(g, beak, ORANGE);
        g.setColor(new Color(0x9C4D35));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new QuadCurve2D.Double(beakX - 19, 165, beakX + 2, 172, beakX + 19, 165));
    }

    private static Shape wing() {
        Path2D shape = new Path2D.Double();
        shape.moveTo(332, 218);
        shape.curveTo(340, 200, 363, 198, 380, 206);
        shape.curveTo(394, 212, 406, 217, 423, 217);
        shape.curveTo(427, 228, 406, 247, 384, 250);
        shape.curveTo(360, 255, 339, 243, 332, 218);
        shape.closePath();
        return shape;
    }

    private static void colored(Graphics2D g, Shape shape, Color color) {
        g.setColor(color);
        g.fill(shape);
        g.setColor(OUTLINE);
        g.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(shape);
    }

    private void guides(Graphics2D g) {
        g.setStroke(new BasicStroke(1.4f));
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g.setColor(new Color(0x267369));
        g.drawLine(239 + HEAD_OFFSET_X, 74, 353 + HEAD_OFFSET_X, 74);
        g.drawLine(239 + HEAD_OFFSET_X, 74, 246 + HEAD_OFFSET_X, 70);
        g.drawLine(353 + HEAD_OFFSET_X, 74, 346 + HEAD_OFFSET_X, 70);
        g.drawString("CABEÇA", 271 + HEAD_OFFSET_X, 61);
        if (wingEnabled) {
            g.drawLine(452, 187, 452, 247);
            g.drawLine(452, 187, 448, 194);
            g.drawLine(452, 247, 448, 240);
            g.drawString("ASA", 463, 222);
        }
    }
}
