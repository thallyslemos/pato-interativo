package br.com.mpu6050;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
class ProtocolTest {
    @Test void parsesVectorsAndTemperature(){
        var p=Protocol.parse("  ang ( -1.5, +2e1, .25 ) ").orElseThrow();
        assertEquals(Protocol.Kind.ANG,p.kind());assertEquals(-1.5,p.x());assertEquals(20,p.y());assertEquals(.25,p.z());
        for(String s:new String[]{"TMP(27ºC)","TMP(27°C)","TMP(27 C)","TMP(27)"})assertEquals(27,Protocol.parse(s).orElseThrow().x());
    }
    @Test void rejectsMalformedAndNonFinite(){
        for(String s:new String[]{"ACE(1,2)","ANG(NaN,0,0)","VEL(1e999,0,0)","TMP(Infinity)","booting...","TMP(23)junk","ACE(1,2,3,4)"})assertTrue(Protocol.parse(s).isEmpty(),s);
    }
    @Test void framesFragmentedUtf8AndRecoversAfterOversize(){
        var f=new Protocol.Framer();var lines=new ArrayList<String>();
        byte[] input=("TMP(25ºC)\r\nANG(1,2,3)\n"+"x".repeat(600)+"\nACE(0,0,9.8)\n").getBytes(StandardCharsets.UTF_8);
        for(byte b:input)f.accept(new byte[]{b},1,lines::add);
        assertEquals(java.util.List.of("TMP(25ºC)","ANG(1,2,3)","ACE(0,0,9.8)"),lines);
    }
}
