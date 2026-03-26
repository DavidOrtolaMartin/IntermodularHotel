package app.controllers;

import javax.swing.JOptionPane;

import app.views.PeliculaView;

public class MainController {
	private PeliculaController controller;
	
	public MainController(PeliculaController controller) {
		this.controller = controller;
	}
	
	 // Login y registro implementados
	//Console.WriteLine("Funcionalidad de login");
	//console.WriteLine("Funcionalidad de registro");
	
	public void run() {
		String opcion;
		do {
			opcion = PeliculaView.menu();
			try {
				switch (opcion) {
				case "1":
					controller.index();
					break;
				case "2":
					controller.show();
					break;
				case "3":
					controller.create();
					break;
				case "4":
					controller.edit();
					break;
				case "5":
					controller.destroy();
					break;
				case "0":
					break;
				default:
					JOptionPane.showMessageDialog(null, "Opción no válida.");
				}
			} catch (Exception e) {
				PeliculaView.mostrarMensaje("Se produjo un error");
				System.out.println("ERROR: " + e.getMessage());
				e.printStackTrace();
			}
		} while (!opcion.equals("0"));
	}
}
