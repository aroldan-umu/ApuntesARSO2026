package RoldanMartinezAlvaro_Jersey.adaptadores;

import RoldanMartinezAlvaro_Jersey.rest.dto.ResumenItemDTO;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface DirectorioApi {

	@GET("ficheros/{nombre}")
	Call<ResumenItemDTO> obtenerFichero(@Path("nombre") String nombre);
}