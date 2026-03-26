package app.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;







public class DB {

	private DB() {
		// Evita instanciación
	}

	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection("jdbc:mysql://localhost:3306/java_peliculas", "root", "");
	}



	public static <T> List<T> queryMany(Connection con, String sql, RowMapper<T> mapper, Object... params) {
		 List<T> todos = new ArrayList<>();
		 
			try(PreparedStatement stmt = con.prepareStatement(sql);){
				bindParams(stmt, params);
				ResultSet rs = stmt.executeQuery();
				while(rs.next()) {
					todos.add(mapper.map(rs));
					
				}
				return todos;
				
			} catch(SQLException e) {
				throw new DataAccessException("error obteniendo los registros de la tabla",e);
			}
	 }
	/*
	public static <T> T queryOne(Connection con, String sql, RowMapper<T> mapper, Object... params) {
		try(PreparedStatement stmt = con.prepareStatement(sql);){
			bindParams(stmt, params);
			
			ResultSet rs = stmt.executeQuery();
			if(rs.next()) {
				return mapper.map(rs);
			}
			return null;
			
		} catch(SQLException e) {
			throw new DataAccessException("error obteniendo los registros de la tabla ",e);
		}
 }*/
	
	public static <T> T queryOne(Connection con, String sql, RowMapper<T> mapper, Object... params) {
		List<T> many = queryMany(con,sql,mapper,params);
		return many.isEmpty() ? null : many.get(0);
	}
	
	// AMPLIACIÓN (OPCIONAL)
	
	public static int update(Connection con, String sql, Object... params) {
		try(PreparedStatement stmt = con.prepareStatement(sql);){
			bindParams(stmt, params);
			
			return stmt.executeUpdate();
		}catch(SQLException e) {
			throw new DataAccessException("No se pudo actualizar el objecto",e);
		}
	}
	
	public static int delete(Connection con, String sql, Object... params) {
		return update(con, sql, params);
	}

	public static int insert(Connection con, String sql, Object... params) {
		int id = 0;
		try(PreparedStatement stmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);){
			
				bindParams(stmt, params);
				stmt.executeUpdate();
				
				ResultSet rs = stmt.getGeneratedKeys();
				if(rs.next()) {
					id = rs.getInt(1);
					return id;
				}
				throw new DataAccessException("Falta campo autoincrement en la tabla");			
			
		}catch (SQLException e) {
			throw new DataAccessException("Error insertando en la tabla",e);
		}		
	}

	private static void bindParams(PreparedStatement stmt, Object[] params) throws SQLException {
		for (int i = 0; i < params.length; i++) {
			stmt.setObject(i + 1, params[i]);
		}
	}
	
}
