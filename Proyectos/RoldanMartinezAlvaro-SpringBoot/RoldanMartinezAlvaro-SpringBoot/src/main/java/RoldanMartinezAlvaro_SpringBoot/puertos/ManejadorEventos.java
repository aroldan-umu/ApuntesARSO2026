package RoldanMartinezAlvaro_SpringBoot.puertos;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import RoldanMartinezAlvaro_SpringBoot.eventos.EventoFicheroCreado;
import RoldanMartinezAlvaro_SpringBoot.servicio.ServicioDirectorio;
// Puerto de entrada
// Adaptador en el paquete "adaptadores"

@Component
public class ManejadorEventos {

	@Autowired
	private ServicioDirectorio servicioDirectorio;

	@Autowired
	private PublicadorEventos publicadorEventos;

	public void crearFichero(String nombre, String contenido) throws IOException {
		this.servicioDirectorio.crearFichero(nombre, contenido);
		this.publicadorEventos.publicarEvento(new EventoFicheroCreado(nombre));
	}

}
