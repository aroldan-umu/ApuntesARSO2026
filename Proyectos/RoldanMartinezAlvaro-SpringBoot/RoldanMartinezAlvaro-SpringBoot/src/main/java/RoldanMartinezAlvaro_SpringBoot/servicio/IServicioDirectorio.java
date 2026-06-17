package RoldanMartinezAlvaro_SpringBoot.servicio;

import java.io.IOException;
import java.util.List;

import RoldanMartinezAlvaro_SpringBoot.excepciones.EntidadNoEncontrada;

public interface IServicioDirectorio {

	ResumenItem crearFichero(String nombre, String contenido) throws IOException;
	List<ResumenItem> obtenerListado() throws IOException;
	ResumenItem recuperar(String nombre) throws EntidadNoEncontrada, IOException;
}
