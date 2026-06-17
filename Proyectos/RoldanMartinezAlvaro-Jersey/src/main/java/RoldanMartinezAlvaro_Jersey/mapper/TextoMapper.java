package RoldanMartinezAlvaro_Jersey.mapper;

import java.time.LocalDate;

import RoldanMartinezAlvaro_Jersey.rest.dto.TextoDTO;

public class TextoMapper {

	private TextoMapper() {} // Evitamos que se pueda instanciar
	
	public static TextoDTO toDTO(String texto, LocalDate fecha) {
		return new TextoDTO(texto, fecha.toString());
	}
}