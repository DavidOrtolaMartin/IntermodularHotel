package app.repositories;

import java.sql.Connection;

import app.database.RowMapper;
import app.entities.Pelicula;

public class PeliculaRepository extends BaseRepository<Pelicula>{

	public  PeliculaRepository(Connection con, RowMapper<Pelicula> mapper) {
		super(con, mapper);
		
	}

	@Override
	public String getTable() {
		return "peliculas";
	}

	@Override
	public String[] getColumnNames() {
		return  new String[] {
				"titulo",
				"anyo"
		};
	}
	
	@Override
	public Object[] getInsertValues(Pelicula p) {
		return new Object[] {p.getTitulo(), p.getAnyo()};
	}
	
	@Override
	public Object[] getUpdateValues(Pelicula p) {
		return new Object[] {p.getTitulo(), p.getAnyo(), p.getId()};
	}
}
