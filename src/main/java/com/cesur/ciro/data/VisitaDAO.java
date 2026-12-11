package com.cesur.ciro.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Date;
import java.math.BigDecimal;

public class VisitaDAO {

    public void insertarVisita(
            Connection con,
            int mascotaId,
            Date fecha,
            String motivo,
            BigDecimal importe
    ) throws SQLException {

        String sql = """
                INSERT INTO visita
                (mascota_id, fecha, motivo, importe)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, mascotaId);
            ps.setDate(2, fecha);
            ps.setString(3, motivo);
            ps.setBigDecimal(4, importe);

            ps.executeUpdate();
        }
    }

    public void actualizarUltimaVisita(
            Connection con,
            int mascotaId,
            Date fecha
    ) throws SQLException {

        String sql = """
                UPDATE mascota
                SET ultima_visita = ?
                WHERE id = ?
                """;

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setDate(1, fecha);
            ps.setInt(2, mascotaId);

            ps.executeUpdate();
        }
    }
}