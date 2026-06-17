package RoldanMartinezAlvaro_SpringBoot.puertos;

import RoldanMartinezAlvaro_SpringBoot.eventos.Evento;

// Puerto de salida
// Adaptador en el paquete "adaptadores"
public interface PublicadorEventos {

	void publicarEvento(Evento evento) ;
}
