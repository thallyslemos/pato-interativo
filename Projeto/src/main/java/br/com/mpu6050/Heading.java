package br.com.mpu6050;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Locale;

final class Heading extends JPanel {
    final HeadingModel model = new HeadingModel();
    boolean valid;
    Heading() { setPreferredSize(new Dimension(320,320)); }
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D)graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(20,28,40)); g.fillRect(0,0,getWidth(),getHeight());
            g.translate(getWidth()/2.0,getHeight()/2.0);
            double r = Math.max(20,Math.min(getWidth(),getHeight())/2.0-38);
            g.setColor(new Color(31,43,59)); g.fill(new Ellipse2D.Double(-r,-r,2*r,2*r));
            g.setColor(Color.WHITE); g.setStroke(new BasicStroke(2));
            g.draw(new Ellipse2D.Double(-r,-r,2*r,2*r));
            String[] compass={"N","NE","E","SE","S","SO","O","NO"};
            for(int deg=0;deg<360;deg+=5) {
                double a=Math.toRadians(deg-90), inner=r-(deg%30==0?15:7);
                g.draw(new Line2D.Double(Math.cos(a)*inner,Math.sin(a)*inner,Math.cos(a)*(r-2),Math.sin(a)*(r-2)));
                if(deg%45==0) {
                    String s=compass[deg/45]; g.setFont(getFont().deriveFont(Font.BOLD,14f));
                    double d=r-30; int width=g.getFontMetrics().stringWidth(s);
                    g.drawString(s,(float)(Math.cos(a)*d-width/2.0),(float)(Math.sin(a)*d+5));
                }
            }
            Graphics2D needle=(Graphics2D)g.create();
            needle.rotate(Math.toRadians(model.displayed()));
            needle.setColor(new Color(255,210,65));
            Path2D arrow=new Path2D.Double();arrow.moveTo(0,-r+42);arrow.lineTo(-9,-r+64);arrow.lineTo(-3,-r+61);arrow.lineTo(-3,r*.35);arrow.lineTo(3,r*.35);arrow.lineTo(3,-r+61);arrow.lineTo(9,-r+64);arrow.closePath();
            needle.fill(arrow);needle.dispose();g.fillOval(-6,-6,12,12);
            g.setColor(Color.WHITE);g.setFont(getFont().deriveFont(Font.BOLD,18f));
            // Truncate at two decimals so a heading below 360 never rounds to 360.00.
            String text=model.received()?String.format(Locale.forLanguageTag("pt-BR"),"%06.2f°",Math.floor(model.value()*100)/100):"—";
            g.drawString(text,-g.getFontMetrics().stringWidth(text)/2,(int)(r+25));
            g.setFont(getFont().deriveFont(Font.PLAIN,12f));g.drawString("PROA RELATIVA",-48,(int)(-r-14));
            if(!valid) {g.setColor(new Color(0,0,0,175));g.fill(new Ellipse2D.Double(-r,-r,2*r,2*r));g.setColor(Color.YELLOW);g.drawString("SEM DADOS ANG",-52,5);}
        } finally {g.dispose();}
    }
}
