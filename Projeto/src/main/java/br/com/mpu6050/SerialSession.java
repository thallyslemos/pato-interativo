package br.com.mpu6050;

import com.fazecast.jSerialComm.SerialPort;
import java.util.function.Consumer;

/** One worker owns the port. Closing is requested without blocking the EDT. */
public final class SerialSession {
    private static final long STARTUP_NANOS = 7_000_000_000L;
    private volatile boolean stopped;
    public void stop() { stopped = true; }
    public void run(String name, Consumer<String> lines, Consumer<String> status, Runnable finished) {
        SerialPort port = null;
        try {
            port = SerialPort.getCommPort(name);
            port.setComPortParameters(115200, 8, SerialPort.ONE_STOP_BIT, SerialPort.NO_PARITY);
            port.setFlowControl(SerialPort.FLOW_CONTROL_DISABLED);
            port.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 200, 0);
            port.clearDTR();
            if (stopped) return;
            if (!port.openPort()) throw new IllegalStateException("Não foi possível abrir a porta. Feche o Monitor Serial e confira permissões.");
            resetNano(port, false);
            status.accept("Conectado a " + name + " · 115200 baud");
            var framer = new Protocol.Framer();
            byte[] buffer = new byte[2048];
            boolean[] angleSeen = {false};
            Consumer<String> receive = line -> {
                if (!angleSeen[0]) {
                    angleSeen[0] = Protocol.parse(line).map(packet -> packet.kind() == Protocol.Kind.ANG).orElse(false);
                }
                lines.accept(line);
            };
            long restartAt = System.nanoTime() + STARTUP_NANOS;
            boolean retried = false;
            while (!stopped) {
                int count = port.readBytes(buffer, buffer.length);
                if (count < 0 || !port.isOpen()) throw new IllegalStateException("Porta removida ou indisponível.");
                if (count > 0) framer.accept(buffer, count, receive);
                if (!angleSeen[0] && !retried && !stopped && System.nanoTime() - restartAt >= 0) {
                    retried = true;
                    resetNano(port, true);
                    framer = new Protocol.Framer();
                    status.accept("Conectado a " + name + " · nova tentativa de leitura");
                }
            }
        } catch (Exception ex) {
            if (!stopped) status.accept("Erro: " + ex.getMessage());
        } finally {
            if (port != null && port.isOpen()) port.closePort();
            if (stopped) status.accept("Desconectado");
            finished.run();
        }
    }

    private void resetNano(SerialPort port, boolean includeRts) throws InterruptedException {
        if (includeRts) port.setDTRandRTS(false, false);
        else port.clearDTR();
        Thread.sleep(150);
        if (stopped) return;
        if (includeRts) port.setDTRandRTS(true, true);
        else port.setDTR();
    }
}
