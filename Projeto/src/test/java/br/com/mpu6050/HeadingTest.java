package br.com.mpu6050;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HeadingTest {
    @Test void normalizesAndOffsetsWithoutChangingRawReference() {
        HeadingModel m=new HeadingModel();m.accept(-10);assertEquals(350,m.value(),1e-9);
        m.zero();assertEquals(0,m.value(),1e-9);m.accept(5);assertEquals(15,m.value(),1e-9);
        m.zero();m.accept(725);assertEquals(0,m.value(),1e-9);
        m.accept(Double.NaN);assertEquals(0,m.value(),1e-9);
        m.reset();assertFalse(m.received());m.accept(360);assertEquals(0,m.value(),1e-9);
        assertEquals(359.999,HeadingModel.normalize(-.001),1e-9);
    }
    @Test void animationCrossesNorthByShortestPathBothWays() {
        HeadingModel m=new HeadingModel();m.accept(359);m.accept(1);m.animate();
        assertEquals(359.44,m.displayed(),1e-9);
        m.reset();m.accept(1);m.accept(359);m.animate();assertEquals(.56,m.displayed(),1e-9);
    }
    @Test void compassPaintsWithAndWithoutData() throws Exception {
        javax.swing.SwingUtilities.invokeAndWait(()->{
            Heading h=new Heading();h.setSize(320,320);
            var image=new java.awt.image.BufferedImage(320,320,java.awt.image.BufferedImage.TYPE_INT_RGB);
            for(boolean valid:new boolean[]{false,true}) {h.valid=valid;h.model.accept(90);var g=image.createGraphics();h.paint(g);g.dispose();}
        });
    }
}
