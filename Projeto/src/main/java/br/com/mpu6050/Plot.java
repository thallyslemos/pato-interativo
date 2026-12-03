package br.com.mpu6050;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayDeque;
import java.util.Locale;

/** All history and drawing are confined to the Swing EDT. */
final class Plot extends JPanel {
    private record Point(double time, double x, double y, double z) {}
    private final ArrayDeque<Point> points = new ArrayDeque<>();
    private final String title;
    private final Color[] colors = {new Color(255,100,100), new Color(90,220,155), new Color(100,170,255)};
    Plot(String title) { this.title=title; setPreferredSize(new Dimension(650,185)); }
    void clear() { points.clear(); repaint(); }
    void add(double time, Protocol.Packet p) {
        points.addLast(new Point(time,p.x(),p.y(),p.z()));
        while (points.size()>3000 || (!points.isEmpty() && points.peekFirst().time < time-20)) points.removeFirst();
    }
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g=(Graphics2D)graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), h=getHeight(), left=75, top=30, bottom=h-25, right=w-15;
            g.setColor(new Color(20,28,40)); g.fillRect(0,0,w,h);
            g.setColor(Color.WHITE); g.drawString(title,12,18);
            for(int k=0;k<3;k++){g.setColor(colors[k]);g.drawString(""+(char)('X'+k),w-105+k*30,18);}
            double limit=1;
            for(Point p:points) limit=Math.max(limit,Math.max(Math.abs(p.x),Math.max(Math.abs(p.y),Math.abs(p.z)))*1.15);
            for(int i=0;i<=4;i++) {
                int y=top+(bottom-top)*i/4;
                g.setColor(new Color(50,62,78));g.drawLine(left,y,right,y);
                g.setColor(Color.LIGHT_GRAY);g.drawString(String.format(Locale.ROOT,"%.2g",limit-i*limit/2),6,y+4);
            }
            g.drawString("−20 s",left,h-7);g.drawString("agora",Math.max(left,right-35),h-7);
            double end=points.isEmpty()?0:points.peekLast().time;
            for(int k=0;k<3;k++) {
                g.setColor(colors[k]); Point previous=null;
                for(Point p:points) {
                    if(previous!=null && p.time-previous.time<1) {
                        double a=k==0?previous.x:k==1?previous.y:previous.z;
                        double b=k==0?p.x:k==1?p.y:p.z;
                        g.drawLine((int)(right+(previous.time-end)/20*(right-left)),(int)((top+bottom)/2.0-a/limit*(bottom-top)/2),
                                   (int)(right+(p.time-end)/20*(right-left)),(int)((top+bottom)/2.0-b/limit*(bottom-top)/2));
                    }
                    previous=p;
                }
            }
        } finally {g.dispose();}
    }
}
