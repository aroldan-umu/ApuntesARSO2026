package RoldanMartinezAlvaro_SpringBoot.adaptadores;

import java.io.IOException;
import java.util.Map;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import RoldanMartinezAlvaro_SpringBoot.puertos.ManejadorEventos;
import RoldanMartinezAlvaro_SpringBoot.rabbitmq.RabbitMQConfig;

// Adaptador del puerto Manejador de Eventos

@Component
public class ConsumidorEventos {

	@Autowired
	private ManejadorEventos manejadorEventos;
	
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void handleEvent(Map<String, String> mensaje) throws IOException {
    	
    	// Importante: el parámetro debe declararse según la estructura de los eventos
    	
        System.out.println("Mensaje recibido: " + mensaje);
        
        if (mensaje.get("tipo").equals("crear-fichero")) {   	
        	this.manejadorEventos.crearFichero(mensaje.get("nombre"),mensaje.get("contenido"));
        }   
    }
}
