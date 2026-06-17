package RoldanMartinezAlvaro_SpringBoot.excepciones;

/**
 * Excepción que se lanza si no existe la entidad a tratar.
 */
@SuppressWarnings("serial")
public class EntidadNoEncontrada extends Exception {

	public EntidadNoEncontrada(String msg) {
		super(msg);		
	}
}