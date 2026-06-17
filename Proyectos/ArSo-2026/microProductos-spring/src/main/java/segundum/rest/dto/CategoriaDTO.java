package segundum.rest.dto;

import java.util.List;

import segundum.modelo.Categoria;

public class CategoriaDTO {

	private String id;
	private String nombre;
	private String descripcion;
	private String ruta;
	private List<String> subcategorias;

	
	public CategoriaDTO() {} // POJO
		
	public CategoriaDTO(String id, String nombre, String descripcion, String ruta, List<String> subcategorias) {
		this.id = id;
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.ruta = ruta;
		this.subcategorias = subcategorias;
	}
	
	
	public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}
	
	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	
	public String getDescripcion() {
		return descripcion;
	}
	
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public String getRuta() {
		return ruta;
	}
	
	public void setRuta(String ruta) {
		this.ruta = ruta;
	}

	public List<String> getSubcategorias() {
		return subcategorias;
	}

	public void setSubcategorias(List<String> subcategorias) {
		this.subcategorias = subcategorias;
	}

	@Override
	public String toString() {
		
		String subcatString = "";
		for(String c: subcategorias) {
			if(subcatString.length()>0) {
				subcatString += ",";
			}
			subcatString += c;
		}
		return "CategoriaDTO [id=" + id + ", nombre=" + nombre + ", descripcion=" + descripcion + ", subcategorias= [" + subcatString + "]]";
	}
	
    public static CategoriaDTO fromEntity(Categoria categoria) {
        return new CategoriaDTO(categoria.getId(), 
        						categoria.getNombre(),
        						categoria.getDescripcion(),
        					    categoria.getRuta(),
        					    categoria.getSubcategorias().stream().map(Categoria::getId).toList());
    }
	
}
