package br.com.mpu6050;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DuckModelTest {
    @Test void tentativaDeConexaoSemDadosRetornaAoCentroEAguardaNeutro() {
        DuckModel model = new DuckModel(true);
        model.zero(angle(10, 20));
        model.apply(angle(25, 35));
        assertEquals(new DuckModel.Pose(15, 15), model.pose());

        model.beginSensorConnection();
        assertEquals(DuckModel.CENTER, model.pose());
        model.apply(angle(30, 40));
        assertEquals(DuckModel.CENTER, model.pose());
    }

    @Test void etapa2AplicaApenasCabecaEImpedeUsarAsa() {
        DuckModel model = new DuckModel(false);
        model.setPose(12, 30);
        assertEquals(new DuckModel.Pose(12, 0), model.pose());
        model.zero(angle(10, 20));
        model.apply(angle(-10, 55));
        assertEquals(new DuckModel.Pose(-20, 0), model.pose());
        model.play(1, 0);
        assertFalse(model.playing());
        assertThrows(IllegalArgumentException.class,
                () -> model.save(1, List.of(DuckModel.CENTER, DuckModel.CENTER)));
    }

    @Test void etapa3MapeiaSinalDosEixosEAplicaFaixaNeutra() {
        DuckModel model = new DuckModel(true);
        model.zero(angle(12, 33));
        model.apply(angle(14, 30));
        assertEquals(DuckModel.CENTER, model.pose());
        model.apply(angle(30, 13));
        assertEquals(new DuckModel.Pose(18, -20), model.pose());
        model.apply(angle(-8, 47));
        assertEquals(new DuckModel.Pose(-20, 14), model.pose());
        model.apply(angle(105, -32));
        assertEquals(new DuckModel.Pose(42, -55), model.pose());
        model.center();
        assertEquals(DuckModel.CENTER, model.pose());
    }

    @Test void rotinasPreCarregadasReproduzemAsSequenciasDaProposta() {
        DuckModel model = new DuckModel(true);
        assertEquals(List.of(new DuckModel.Pose(-32, 0), DuckModel.CENTER, new DuckModel.Pose(32, 0),
                DuckModel.CENTER), model.routine(0));
        assertEquals(List.of(new DuckModel.Pose(0, 43), DuckModel.CENTER, new DuckModel.Pose(0, 43),
                DuckModel.CENTER), model.routine(1));
        model.play(0, 0);
        model.advance(3 * DuckModel.MOVE_MS);
        assertEquals(new DuckModel.Pose(32, 0), model.pose());
        model.advance(4 * DuckModel.MOVE_MS);
        assertEquals(DuckModel.CENTER, model.pose());
        assertFalse(model.playing());
    }

    @Test void gravacaoCopiaOsPontosEReproducaoInterpolaSemSaltar() {
        DuckModel model = new DuckModel(true);
        var points = new ArrayList<>(List.of(new DuckModel.Pose(20, 10), DuckModel.CENTER));
        model.save(0, points);
        points.clear();
        model.play(0, 1000);
        assertEquals(1, model.advance(1375));
        assertEquals(new DuckModel.Pose(10, 5), model.pose());
        model.stop();
        model.advance(3000);
        assertEquals(new DuckModel.Pose(10, 5), model.pose());
        assertFalse(model.playing());
        assertThrows(IllegalArgumentException.class, () -> model.save(0, List.of(DuckModel.CENTER)));
        assertThrows(IllegalArgumentException.class, () -> model.save(0,
                List.of(DuckModel.CENTER, new DuckModel.Pose(Double.NaN, 0))));
    }

    private Protocol.Packet angle(double x, double y) {
        return new Protocol.Packet(Protocol.Kind.ANG, x, y, 18);
    }
}
