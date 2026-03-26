package app.database;

import java.sql.ResultSet;
import java.sql.SQLException;

import app.entities.Pelicula;

public class PeliculaMapper implements RowMapper<Pelicula>{

	@Override
	public Pelicula map(ResultSet rs) throws SQLException {
		int id = rs.getInt("id");
		String titulo = rs.getString("titulo");
		int anyo = rs.getInt("anyo");
		return new Pelicula(id,titulo,anyo);
	}


}
