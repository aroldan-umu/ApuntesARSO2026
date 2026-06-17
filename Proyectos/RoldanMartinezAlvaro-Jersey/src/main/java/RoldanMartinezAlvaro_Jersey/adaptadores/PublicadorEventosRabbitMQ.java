package RoldanMartinezAlvaro_Jersey.adaptadores;

import java.io.IOException;

import com.google.gson.Gson;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import RoldanMartinezAlvaro_Jersey.eventos.Evento;
import RoldanMartinezAlvaro_Jersey.puertos.PublicadorEventos;


// Adaptador del puerto de salida del publicador de eventos
public class PublicadorEventosRabbitMQ implements PublicadorEventos {

	public PublicadorEventosRabbitMQ() {
		
		
		try {
			String uri = "amqp://guest:guest@localhost:5672";
			
			ConnectionFactory factory = new ConnectionFactory();
			factory.setUri(uri);

			Connection connection = factory.newConnection();
			Channel channel = connection.createChannel();

			String exchangeName = "arso";
			boolean durable = true;
			channel.exchangeDeclare(exchangeName,"direct", durable);
			
			channel.close();
			connection.close();
			}
			catch(Exception e) {
				throw new RuntimeException(e);
			}		
		
	}
	
	@Override
	public void publicarEvento(Evento evento) throws IOException {
		
		try {
		String uri = "amqp://guest:guest@localhost:5672";
		
		ConnectionFactory factory = new ConnectionFactory();
		factory.setUri(uri);

		Connection connection = factory.newConnection();
		Channel channel = connection.createChannel();

		Gson gson = new Gson();
		
		String mensaje = gson.toJson(evento);

		channel.basicPublish("arso", "arso.proxy." + evento.getTipo(), new AMQP.BasicProperties.Builder()
				.contentType("application/json")
				.build(), mensaje.getBytes());
		
		channel.close();
		connection.close();
		}
		catch(Exception e) {
			throw new IOException(e);
		}
		
	}

}
