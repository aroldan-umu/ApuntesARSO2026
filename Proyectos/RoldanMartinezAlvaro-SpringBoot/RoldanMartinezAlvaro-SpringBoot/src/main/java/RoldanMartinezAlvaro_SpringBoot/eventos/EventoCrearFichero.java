package RoldanMartinezAlvaro_SpringBoot.eventos;

public class EventoCrearFichero extends Evento {

	private String nombre;
	private String contenido;
	
	public EventoCrearFichero(String id, String nombre, String contenido) {
		super(id, "crear-fichero");
		
		this.nombre = nombre;
		this.contenido = contenido;
	}

	public String getNombre() {
		return nombre;
	}

	public String getContenido() {
		return contenido;
	}
}
