package RoldanMartinezAlvaro_SpringBoot.rest.dto;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO de la entidad Tiempo")
public class TiempoDTO {

	@Schema(description = "Año de la fecha actual")
	private String year;
	@Schema(description = "Mes de la fecha actual")
	private String month;
	@Schema(description = "Día de la fecha actual")
	private String day;
	
	public TiempoDTO() {}
	
	public TiempoDTO(String year, String month, String day) {
		this.year = year;
		this.month = month;
		this.day = day;
	}

	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
	}

	public String getMonth() {
		return month;
	}

	public void setMonth(String month) {
		this.month = month;
	}

	public String getDay() {
		return day;
	}

	public void setDay(String day) {
		this.day = day;
	}
	
	public static TiempoDTO fromLocalDate(LocalDate fecha) {

		return new TiempoDTO(String.valueOf(fecha.getYear()), 
							 String.valueOf(fecha.getMonthValue()),
							 String.valueOf(fecha.getDayOfMonth()));

	}
}
