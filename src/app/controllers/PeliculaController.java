package app.controllers;

import java.util.List;

import app.entities.Pelicula;
import app.repositories.PeliculaRepository;
import app.views.PeliculaView;

public class PeliculaController {

	private PeliculaRepository repo;

	public PeliculaController(PeliculaRepository repo) {
		this.repo = repo;
	}

	public void index() {
		List<Pelicula> peliculas = this.repo.findAll();
		if (peliculas.isEmpty()) {
			PeliculaView.mostrarMensaje("No hay peliculas registradas");
		} else {
			PeliculaView.index(peliculas);
		}
	}
	
	public void show() {
		int id = Integer.parseInt(PeliculaView.solicitarDato("Dame el id de la película"));
		Pelicula pelicula = this.repo.find(id);
		
		if (pelicula == null) {
			PeliculaView.mostrarMensaje("No se encontró la película con id = " + id);
		} else {
			PeliculaView.show(pelicula);
		}
	}

	
	

	public void create() {

		Pelicula pelicula = new Pelicula(
			null,
			PeliculaView.solicitarDato("Dame el título"),
			Integer.parseInt(PeliculaView.solicitarDato("Dame el año"))
		);
		this.repo.insert(pelicula);
		PeliculaView.mostrarMensaje("Se ha registrado la película.");
		return;
	}

	public void edit() {

		int id = Integer.parseInt(PeliculaView.solicitarDato("Dame el identificador de la película"));
		
		Pelicula pelicula = this.repo.find(id);

		if (pelicula == null) {
			PeliculaView.mostrarMensaje("ID no válido.");
			return;
		}
		
		String titulo = PeliculaView.solicitarDato("Título (antes " + pelicula.getTitulo() + ")");
		pelicula.setTitulo(titulo);
		
		int anyo = Integer.parseInt(PeliculaView.solicitarDato("Año (antes " + pelicula.getAnyo() + ")"));
		pelicula.setAnyo(anyo);
		
		repo.update(pelicula);

		PeliculaView.mostrarMensaje("Datos de la película actualizados.");
	}

	public void destroy() {

		int id = Integer.parseInt(PeliculaView.solicitarDato("Dame el identificador de la película"));
		
		Pelicula pelicula = this.repo.find(id);
		
		if(pelicula == null) {
			PeliculaView.mostrarMensaje("Id no registrado.");
		} else {
			this.repo.delete(pelicula.getId());
			PeliculaView.mostrarMensaje("Película eliminada.");
		}
	}
	

}
