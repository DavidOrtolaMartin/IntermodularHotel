package app.database;

import java.sql.ResultSet;
import java.sql.SQLException;

public interface RowMapper <T> {
	
	public abstract T map(ResultSet rs) throws SQLException;

}
