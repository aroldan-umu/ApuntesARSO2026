package RoldanMartinezAlvaro_Jersey.eventos;

public class EventoFicheroCreado extends Evento {

	private String nombre;

	public EventoFicheroCreado(String id, String nombre) {
		super(id, "fichero-creado");
		this.nombre = nombre;
	}

	public String getNombre() {
		return nombre;
	}
}
