package app.entities;

public class Pelicula {

	//  Pelicula(id, titulo, anyo)
	private Integer id;
	private String titulo;
	private int anyo;
	
	public Pelicula(Integer id, String titulo, int anyo) {
		this.id = id;
		this.titulo = titulo;
		this.anyo = anyo;
	}

	public Integer getId() {
		return id;
	}

	public String getTitulo() {
		return titulo;
	}

	public int getAnyo() {
		return anyo;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public void setAnyo(int anyo) {
		this.anyo = anyo;
	}

	@Override
	public String toString() {
		return "Pelicula [id=" + id + ", titulo=" + titulo + ", anyo=" + anyo + "]";
	}
}
