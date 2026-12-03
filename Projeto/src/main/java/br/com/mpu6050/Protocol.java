package br.com.mpu6050;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/** Stateless packet parsing and bounded, incremental UTF-8 line framing. */
public final class Protocol {
    private Protocol() {}
    public enum Kind { ACE, ANG, VEL, TMP }
    public record Packet(Kind kind, double x, double y, double z) {}
    private static final String N = "([+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?)";
    private static final Pattern VECTOR = Pattern.compile("^\\s*(ACE|ANG|VEL)\\s*\\(\\s*"+N+"\\s*,\\s*"+N+"\\s*,\\s*"+N+"\\s*\\)\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern TEMP = Pattern.compile("^\\s*TMP\\s*\\(\\s*"+N+"\\s*(?:[°º]\\s*C|C)?\\s*\\)\\s*$", Pattern.CASE_INSENSITIVE);
    public static Optional<Packet> parse(String line) {
        if (line == null || line.length() > 512) return Optional.empty();
        try {
            var m = VECTOR.matcher(line);
            Packet p;
            if (m.matches()) p = new Packet(Kind.valueOf(m.group(1).toUpperCase(java.util.Locale.ROOT)), Double.parseDouble(m.group(2)), Double.parseDouble(m.group(3)), Double.parseDouble(m.group(4)));
            else {
                m = TEMP.matcher(line);
                if (!m.matches()) return Optional.empty();
                p = new Packet(Kind.TMP, Double.parseDouble(m.group(1)), 0, 0);
            }
            return Double.isFinite(p.x) && Double.isFinite(p.y) && Double.isFinite(p.z) ? Optional.of(p) : Optional.empty();
        } catch (IllegalArgumentException ex) { return Optional.empty(); }
    }
    public static final class Framer {
        private final byte[] line = new byte[512];
        private int size;
        private boolean overflow;
        public void accept(byte[] bytes, int count, Consumer<String> sink) {
            for (int i=0; i<count; i++) {
                int b = bytes[i] & 255;
                if (b == '\n') {
                    if (!overflow) sink.accept(new String(line, 0, size, StandardCharsets.UTF_8));
                    size=0; overflow=false;
                } else if (b != '\r' && !overflow) {
                    if (size == line.length) { overflow=true; size=0; }
                    else line[size++] = bytes[i];
                }
            }
        }
    }
}
