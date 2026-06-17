package RoldanMartinezAlvaro_Jersey.puertos;

// Implementación puerto de entrada (se realiza en la capa del dominio)
public class ManejadorEventosImpl implements ManejadorEventos {

	@Override
	public void ficheroCreado(String id, String nombre) {
		
		System.out.println("evento fichero creado proceado");
		
	}

}
