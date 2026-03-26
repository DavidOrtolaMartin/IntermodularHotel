package app.repositories;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.database.DB;

import app.database.RowMapper;
import app.entities.Pelicula;

public abstract class BaseRepository<T> {

	private Connection con;
	private RowMapper<T> mapper;
	
	protected BaseRepository(Connection con, RowMapper<T> mapper) {
		this.con = con;
		this.mapper = mapper;
	}
	
	public abstract String getTable();
	public String getPrimaryKeyName() {
		return "id";
	}
	
	// OPCIONAL
	
	public abstract String[] getColumnNames();
	public abstract Object[] getInsertValues(T instance);
	public abstract Object[] getUpdateValues(T instance);
	
	// para el opcional, el find y findall obligatorio 
	
	
	public T find(int id) {
		String sql = "select * from " + getTable() + " where " + getPrimaryKeyName() + " =?";
		return DB.queryOne(con,sql,mapper,id); //puedo pasar id o new Objects[]{id} 
	}
	
	public List<T> findAll() {
		String sql = "select * from " + getTable(); 
		return DB.queryMany(con,sql,mapper);
	}
	
	// OPCIONAL
	
	public int insert(T instance) { // instance o object 
	 
		String sql = buildInsertSql();
	return DB.insert(con,sql,getInsertValues( instance));
	}
	
	public int update(T instance) {
		
		String sql = buildUpdateSql();
		System.out.println(sql);
		return DB.update(con, sql, getUpdateValues(instance));
	}
	
	public boolean delete(int id) {
		String sql = "DELETE FROM  " + getTable() + " WHERE " + getPrimaryKeyName() + " = ?";
		return DB.delete(con, sql, id) == 1;
	}
	
	private String buildInsertSql() {
		List<String> columns = new ArrayList<>(List.of(getColumnNames()));
		columns.remove(getPrimaryKeyName());
		String columnsCsv = String.join(", ", columns);

		String[] placeholders = new String[columns.size()];
		Arrays.fill(placeholders, "?");
		String placeholdersCsv = String.join(", ", placeholders);

		return "INSERT INTO " + getTable() + " (" + columnsCsv + ") VALUES (" + placeholdersCsv + ")";
	}
	
	private String buildUpdateSql() {
		List<String> columns = new ArrayList<>(List.of(getColumnNames()));
		columns.remove(getPrimaryKeyName());

		List<String> assignments = new ArrayList<>();
		for (String column : columns) {
			assignments.add(column + " = ?");
		}

		String set = String.join(", ", assignments);

		return "UPDATE " + getTable() + " SET " + set + " WHERE " + getPrimaryKeyName() + " = ?";
	}
	
}
