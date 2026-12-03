package br.com.mpu6050;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;

final class Horizon extends JPanel {
    double pitch, roll;
    boolean valid;
    Horizon() {setPreferredSize(new Dimension(360,360));}
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g=(Graphics2D)graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), h=getHeight(); double r=Math.max(30,Math.min(w,h)/2.0-28);
            g.setColor(new Color(20,28,40));g.fillRect(0,0,w,h);
            g.translate(w/2.0,h/2.0);
            Shape circle=new Ellipse2D.Double(-r,-r,2*r,2*r);
            g.clip(circle);
            Graphics2D scene=(Graphics2D)g.create();
            scene.rotate(Math.toRadians(-roll));
            // Positive pitch moves the earth/sky boundary downward.
            scene.translate(0,Math.max(-90,Math.min(90,pitch))*r/45);
            scene.setColor(new Color(53,140,202));scene.fillRect((int)-r*6,(int)-r*6,(int)r*12,(int)r*6);
            scene.setColor(new Color(143,88,48));scene.fillRect((int)-r*6,0,(int)r*12,(int)r*6);
            scene.setColor(Color.WHITE);scene.setStroke(new BasicStroke(2));scene.drawLine((int)-r*5,0,(int)r*5,0);
            for(int deg=-80;deg<=80;deg+=10) {
                if(deg==0)continue; int y=(int)(-deg*r/45), half=deg%20==0?35:20;
                scene.drawLine(-half,y,half,y);scene.drawString(Integer.toString(Math.abs(deg)),half+6,y+4);
            }
            scene.dispose();g.setClip(null);
            g.setColor(Color.WHITE);g.setStroke(new BasicStroke(3));g.draw(circle);
            for(int deg=-60;deg<=60;deg+=10){
                double a=Math.toRadians(deg-90);g.drawLine((int)(Math.cos(a)*(r-14)),(int)(Math.sin(a)*(r-14)),(int)(Math.cos(a)*(r-3)),(int)(Math.sin(a)*(r-3)));
            }
            g.setColor(Color.YELLOW);g.setStroke(new BasicStroke(4));
            g.drawLine(-65,0,-20,0);g.drawLine(-20,0,-20,10);g.drawLine(20,10,20,0);g.drawLine(20,0,65,0);g.fillOval(-4,-4,8,8);
            double a=Math.toRadians(-roll-90);
            int px=(int)(Math.cos(a)*(r-23)),py=(int)(Math.sin(a)*(r-23));g.fillOval(px-4,py-4,8,8);
            if(!valid){g.setColor(new Color(0,0,0,170));g.fill(circle);g.setColor(Color.YELLOW);g.drawString("SEM DADOS ANG",-58,5);}
        } finally {g.dispose();}
    }
}
