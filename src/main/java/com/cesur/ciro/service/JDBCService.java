package com.cesur.ciro.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import java.sql.Types;
import java.util.List;
import com.cesur.ciro.data.VisitaDAO;
import java.math.BigDecimal;
import com.cesur.ciro.data.FacturaDAO;
import java.util.Map;

public class JDBCService {

    private final String url;
    private final String usuario;
    private final String password;

    public JDBCService(String url, String usuario,
                       String password) {

        this.url = url;
        this.usuario = usuario;
        this.password = password;
    }

    private Connection conectar() throws SQLException {

        return DriverManager.getConnection(
                url, usuario, password
        );
    }


    // H3 importarMascotas
    public int importarMascotas(
            List<FicheroService.MascotaJson> mascotas
    ) throws SQLException {

        String sqlBuscar = """
            SELECT id FROM mascota
            WHERE nombre = ? AND nombre_dueno = ?
            """;

        String sqlInsertar = """
            INSERT INTO mascota
            (nombre, especie, fecha_nacimiento,
             nombre_dueno, telefono_dueno, ultima_visita)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        int insertadas = 0;

        try (Connection con = conectar();
             PreparedStatement buscar =
                     con.prepareStatement(sqlBuscar);
             PreparedStatement insertar =
                     con.prepareStatement(sqlInsertar)) {

            for (var mascota : mascotas) {

                buscar.setString(1, mascota.nombre());
                buscar.setString(2, mascota.nombreDueno());

                boolean existe;

                try (ResultSet rs = buscar.executeQuery()) {

                    existe = rs.next();
                }

                if (!existe) {

                    insertar.setString(1, mascota.nombre());
                    insertar.setString(2, mascota.especie());

                    insertar.setDate(3,
                            Date.valueOf(mascota.fechaNacimiento()));

                    insertar.setString(4, mascota.nombreDueno());
                    insertar.setString(5, mascota.telefonoDueno());

                    if (mascota.ultimaVisita() == null) {

                        insertar.setNull(6, Types.DATE);

                    } else {

                        insertar.setDate(6,
                                Date.valueOf(mascota.ultimaVisita()));
                    }

                    insertadas += insertar.executeUpdate();
                }
            }
        }

        return insertadas;
    }


    // H4 registrarVisita
    public void registrarVisita(
            int mascotaId,
            String fecha,
            String motivo,
            BigDecimal importe
    ) throws SQLException {

        VisitaDAO visitaDAO = new VisitaDAO();

        Date fechaSql = Date.valueOf(fecha);

        try (Connection con = conectar()) {

            con.setAutoCommit(false);

            try {

                String sql = """
                    SELECT id FROM mascota
                    WHERE id = ?
                    """;

                try (PreparedStatement ps =
                             con.prepareStatement(sql)) {

                    ps.setInt(1, mascotaId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "La mascota no existe"
                            );
                        }
                    }
                }

                visitaDAO.insertarVisita(
                        con,
                        mascotaId,
                        fechaSql,
                        motivo,
                        importe
                );

                visitaDAO.actualizarUltimaVisita(
                        con,
                        mascotaId,
                        fechaSql
                );

                con.commit();

            } catch (SQLException e) {

                con.rollback();

                throw e;
            }
        }

    }

    // H5 facturacionPorMascota
    public Map<Integer, BigDecimal> facturacionPorMascota()
            throws SQLException {

        FacturaDAO facturaDAO = new FacturaDAO();

        try (Connection con = conectar()) {

            return facturaDAO.facturacionPorMascota(con);
        }
    }

}