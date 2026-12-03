package br.com.mpu6050;

import org.junit.jupiter.api.Test;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.image.BufferedImage;
import static org.junit.jupiter.api.Assertions.*;

class RenderingTest {
    @Test void drawsSkyGroundAndBankOnEdt() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            Horizon h=new Horizon();h.setSize(360,360);h.valid=true;
            BufferedImage image=new BufferedImage(360,360,BufferedImage.TYPE_INT_RGB);
            var g=image.createGraphics();h.paint(g);g.dispose();
            assertEquals(new Color(53,140,202).getRGB(),image.getRGB(110,120));
            assertEquals(new Color(143,88,48).getRGB(),image.getRGB(110,240));
            h.pitch=30;h.roll=45;g=image.createGraphics();h.paint(g);g.dispose();
            Plot plot=new Plot("Teste");plot.setSize(650,185);
            plot.add(0,new Protocol.Packet(Protocol.Kind.ACE,0,0,9.8));
            plot.add(.1,new Protocol.Packet(Protocol.Kind.ACE,-1,2,9.7));
            g=new BufferedImage(650,185,BufferedImage.TYPE_INT_RGB).createGraphics();plot.paint(g);g.dispose();
        });
    }
    @Test void serialLibraryLoads(){assertFalse(com.fazecast.jSerialComm.SerialPort.getVersion().isBlank());}
}
