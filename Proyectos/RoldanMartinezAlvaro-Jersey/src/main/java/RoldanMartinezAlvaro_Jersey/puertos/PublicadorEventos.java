package RoldanMartinezAlvaro_Jersey.puertos;

import java.io.IOException;

import RoldanMartinezAlvaro_Jersey.eventos.Evento;

// puerto de salida
// su implementación está en el paquete "adaptadores"
public interface PublicadorEventos {

	void publicarEvento(Evento evento) throws IOException;
}
