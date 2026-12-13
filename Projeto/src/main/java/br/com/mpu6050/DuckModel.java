package br.com.mpu6050;

import java.util.ArrayList;
import java.util.List;

final class DuckModel {
    static final int MAX_POINTS = 12;
    static final long MOVE_MS = 750;
    static final double HEAD_LIMIT = 42;
    static final double WING_LIMIT = 55;
    static final double NEUTRAL_BAND = 3;
    static final Pose CENTER = new Pose(0, 0);
    static final List<String> NAMES = List.of("Olhar para os lados", "Bater a asa");

    record Pose(double head, double wing) {
        Pose between(Pose target, double fraction) {
            double smooth = fraction * fraction * (3 - 2 * fraction);
            return new Pose(head + (target.head - head) * smooth,
                            wing + (target.wing - wing) * smooth);
        }
    }

    private final boolean wingEnabled;
    private Pose pose = CENTER;
    private Pose reference;
    private final List<List<Pose>> routines = new ArrayList<>(List.of(
            List.of(new Pose(-32, 0), CENTER, new Pose(32, 0), CENTER),
            List.of(new Pose(0, 43), CENTER, new Pose(0, 43), CENTER)));
    private List<Pose> playing = List.of();
    private Pose startPose;
    private long started;

    DuckModel(boolean wingEnabled) { this.wingEnabled = wingEnabled; }

    Pose pose() { return pose; }
    boolean wingEnabled() { return wingEnabled; }
    boolean available(int slot) { return slot == 0 || (slot == 1 && wingEnabled); }
    boolean playing() { return !playing.isEmpty(); }
    List<Pose> routine(int slot) { return routines.get(slot); }

    void setPose(double head, double wing) {
        pose = new Pose(clamp(head, HEAD_LIMIT), wingEnabled ? clamp(wing, WING_LIMIT) : 0);
    }

    void center() { pose = CENTER; }

    private static double clamp(double angle, double limit) {
        return Math.max(-limit, Math.min(limit, angle));
    }

    private static double sensorAngle(double current, double reference) {
        double relative = Math.IEEEremainder(current - reference, 360);
        return Math.abs(relative) <= NEUTRAL_BAND ? 0 : relative;
    }

    void zero(Protocol.Packet sample) {
        reference = new Pose(sample.x(), sample.y());
        center();
    }

    void clearReference() { reference = null; }

    void beginSensorConnection() {
        clearReference();
        center();
    }

    void apply(Protocol.Packet sample) {
        if (reference != null) {
            setPose(sensorAngle(sample.x(), reference.head()),
                    sensorAngle(sample.y(), reference.wing()));
        }
    }

    void save(int slot, List<Pose> points) {
        if (!available(slot) || points.size() < 2 || points.size() > MAX_POINTS
                || points.stream().anyMatch(point -> !valid(point))) {
            throw new IllegalArgumentException("Rotina ou conjunto de posições inválido.");
        }
        routines.set(slot, List.copyOf(points));
    }

    private boolean valid(Pose point) {
        return Double.isFinite(point.head()) && Math.abs(point.head()) <= HEAD_LIMIT
                && Double.isFinite(point.wing()) && Math.abs(point.wing()) <= WING_LIMIT
                && (wingEnabled || point.wing() == 0);
    }

    void play(int slot, long now) {
        if (!available(slot)) return;
        startPose = pose;
        started = now;
        playing = routine(slot);
    }

    int advance(long now) {
        if (!playing()) return 0;
        long elapsed = Math.max(0, now - started);
        int index = (int) Math.min(playing.size(), elapsed / MOVE_MS);
        if (index == playing.size()) {
            pose = playing.get(index - 1);
            stop();
            return index;
        }
        Pose from = index == 0 ? startPose : playing.get(index - 1);
        pose = from.between(playing.get(index), (elapsed % MOVE_MS) / (double) MOVE_MS);
        return index + 1;
    }

    void stop() { playing = List.of(); }
}
