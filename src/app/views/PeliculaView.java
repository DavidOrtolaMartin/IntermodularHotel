package app.views;

import java.util.List;

import javax.swing.JOptionPane;

import app.entities.Pelicula;

public class PeliculaView {
	
	public static String menu() {
		String menu = """
				_____PELICULAS____
				
				1- Listar
				2- Buscar por id
				3- Crear pelicula
				4- Editar pelicula
				5- Eliminar pelicula
				
				0- Salir
				""";
		return JOptionPane.showInputDialog(null, menu);
	}
	
	public static void mostrarMensaje(String mensaje) {
		JOptionPane.showMessageDialog(null, mensaje);
	}
	
	public static String solicitarDato(String mensaje) {
		return JOptionPane.showInputDialog(null, mensaje);
	}
	
	public static void index(List<Pelicula> peliculas) {
		String titulo = "Películas en catálogo";
		TablePrinter.showInDialog(peliculas.toArray(), titulo);
	}
	
	public static void show(Pelicula pelicula) {
		String titulo = "Datos de la película";
		TablePrinter.showInDialog(new Pelicula[] {pelicula}, titulo);
	}
	
	public static void indexAnyo(List<Pelicula> peliculas, int anyo) {
		String titulo = "Películas de  " + anyo;
		TablePrinter.showInDialog(peliculas.toArray(), titulo);
	}
}
