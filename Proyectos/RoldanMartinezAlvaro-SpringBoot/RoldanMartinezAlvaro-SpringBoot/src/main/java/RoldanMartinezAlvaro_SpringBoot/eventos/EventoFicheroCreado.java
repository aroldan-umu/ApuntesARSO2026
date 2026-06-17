package RoldanMartinezAlvaro_SpringBoot.eventos;

public class EventoFicheroCreado extends Evento {

	private String nombre;

	public EventoFicheroCreado(String nombre) {
		super(nombre, "fichero-creado");
		this.nombre = nombre;
	}

	public String getNombre() {
		return nombre;
	}
}
