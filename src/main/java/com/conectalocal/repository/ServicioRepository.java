package com.conectalocal.repository;

import com.conectalocal.model.Servicio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class ServicioRepository {

    private final JdbcTemplate jdbcTemplate;

    public ServicioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Servicio guardar(Servicio servicio) {
        String sql = "INSERT INTO servicios " +
                "(nombre, descripcion, categoria, precio, ubicacion) " +
                "VALUES (?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, servicio.getNombre());
            statement.setString(2, servicio.getDescripcion());
            statement.setString(3, servicio.getCategoria());
            statement.setDouble(4, servicio.getPrecio());
            statement.setString(5, servicio.getUbicacion());
            return statement;
        }, keyHolder);

        servicio.setId(keyHolder.getKey().intValue());
        return servicio;
    }

    public List<Servicio> listar() {
        String sql = "SELECT id, nombre, descripcion, categoria, precio, ubicacion " +
                "FROM servicios ORDER BY id";

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Servicio(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getString("categoria"),
                        rs.getDouble("precio"),
                        rs.getString("ubicacion")
                )
        );
    }

    public Optional<Servicio> buscarPorId(Integer id) {
        String sql = "SELECT id, nombre, descripcion, categoria, precio, ubicacion " +
                "FROM servicios WHERE id = ?";

        List<Servicio> resultados = jdbcTemplate.query(sql,
                new Object[]{id},
                (rs, rowNum) -> new Servicio(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getString("categoria"),
                        rs.getDouble("precio"),
                        rs.getString("ubicacion")
                ));

        return resultados.stream().findFirst();
    }

    public boolean actualizar(Integer id, Servicio servicio) {
        String sql = "UPDATE servicios SET nombre = ?, descripcion = ?, " +
                "categoria = ?, precio = ?, ubicacion = ? WHERE id = ?";

        int filas = jdbcTemplate.update(sql,
                servicio.getNombre(),
                servicio.getDescripcion(),
                servicio.getCategoria(),
                servicio.getPrecio(),
                servicio.getUbicacion(),
                id);

        return filas > 0;
    }

    public boolean eliminar(Integer id) {
        String sql = "DELETE FROM servicios WHERE id = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }
}
