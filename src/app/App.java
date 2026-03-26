package app;

import java.sql.Connection;

import app.controllers.MainController;
import app.controllers.PeliculaController;
import app.database.DB;
import app.database.RowMapper;
import app.database.PeliculaMapper;
import app.entities.Pelicula;
import app.repositories.PeliculaRepository;

public class App {

	public static void main(String[] args) {

		try (Connection con = DB.getConnection();){
			RowMapper<Pelicula> mapper = new PeliculaMapper();
			PeliculaRepository repo = new PeliculaRepository(con, mapper);
			PeliculaController controller = new PeliculaController(repo);
			MainController mainController = new MainController(controller);
			mainController.run();
		} catch (Throwable e) {
			System.out.println(e.getMessage());
			e.printStackTrace();
		}
	}

}
