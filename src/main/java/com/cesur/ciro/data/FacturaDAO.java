package com.cesur.ciro.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class FacturaDAO {

    public Map<Integer, BigDecimal> facturacionPorMascota(
            Connection con
    ) throws SQLException {

        String sql = """
                SELECT m.id, SUM(v.importe) AS total
                FROM mascota m
                LEFT JOIN visita v ON m.id = v.mascota_id
                GROUP BY m.id
                """;

        Map<Integer, BigDecimal> facturacion =
                new HashMap<>();

        try (PreparedStatement ps =
                     con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("id");

                BigDecimal total =
                        rs.getBigDecimal("total");

                if (total == null) { //mascotas que no tienen visitas devuelven null pero queremos que devcuelva 0
                    total = BigDecimal.ZERO;
                }

                facturacion.put(id, total);//guardar
            }
        }

        return facturacion;
    }
}