package RoldanMartinezAlvaro_Jersey.adaptadores;

import java.io.IOException;

import RoldanMartinezAlvaro_Jersey.puertos.ClienteDirectorio;
import RoldanMartinezAlvaro_Jersey.rest.dto.ResumenItemDTO;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ClienteDirectorioRetrofit implements ClienteDirectorio {

	private final DirectorioApi api;

	public ClienteDirectorioRetrofit() {
		Retrofit retrofit = new Retrofit.Builder()
                  .baseUrl("http://localhost:8081/")
                  .addConverterFactory(GsonConverterFactory.create())
                  .build();
		this.api = retrofit.create(DirectorioApi.class);
	}

	@Override
	public ResumenItemDTO obtenerFichero(String nombre) throws IOException {
		return api.obtenerFichero(nombre).execute().body();
	}
}