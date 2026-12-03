package br.com.mpu6050;

/** Relative heading; all calls occur on the Swing event thread. */
final class HeadingModel {
    private double raw, offset, displayed;
    private boolean received;
    static double normalize(double degrees) {
        double n = degrees % 360.0;
        return n < 0 ? n + 360.0 : n;
    }
    void accept(double z) {
        if (!Double.isFinite(z)) return;
        raw = normalize(z);
        if (!received) { received = true; displayed = value(); }
    }
    double value() { return normalize(raw - offset); }
    double displayed() { return displayed; }
    boolean received() { return received; }
    void zero() { if (received) { offset = raw; displayed = 0; } }
    void animate() { displayed = normalize(displayed + Math.IEEEremainder(value() - displayed, 360) * .22); }
    void reset() { raw = offset = displayed = 0; received = false; }
}
