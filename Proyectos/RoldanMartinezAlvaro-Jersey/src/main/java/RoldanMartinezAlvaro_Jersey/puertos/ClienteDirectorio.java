package RoldanMartinezAlvaro_Jersey.puertos;

import java.io.IOException;
import RoldanMartinezAlvaro_Jersey.rest.dto.ResumenItemDTO;

public interface ClienteDirectorio {
	ResumenItemDTO obtenerFichero(String nombre) throws IOException;
}
