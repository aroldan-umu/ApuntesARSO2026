package segundum.modelo;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import repositorio.Identificable;

@XmlRootElement // anotación JAXB
@Entity			// anotación JPA
public class Categoria implements Identificable {

	@Id
	private String id;
	private String nombre;
	@Lob
	private String descripcion;
	private String ruta;
	
	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinTable(
		name = "subcategorias",
		joinColumns = @JoinColumn(name = "ID_CATEGORIA"),
		inverseJoinColumns = @JoinColumn(name = "ID_SUBCATEGORIA")
	)
	private List<Categoria> subcategorias;

	
	public Categoria() { // POJO
		
	}
	
	public Categoria(String id, String nombre, String descripcion, String ruta, List<Categoria> subcategorias) {
		this.id = id;
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.ruta = ruta;
		this.subcategorias = subcategorias;
	}
	
	@XmlAttribute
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
	@XmlAttribute
	public String getRuta() {
		return ruta;
	}
	public void setRuta(String ruta) {
		this.ruta = ruta;
	}
	@XmlElement(name="categoria")
	public List<Categoria> getSubcategorias() {
		return subcategorias;
	}
	public void setSubcategorias(List<Categoria> subcategorias) {
		this.subcategorias = subcategorias;
	}

	@Override
	public String toString() {
		
		String subcatString = "";
		for(Categoria c: subcategorias) {
			if(subcatString.length()>0) {
				subcatString += ",";
			}
			subcatString += c.id;
		}
		return "Categoria [id=" + id + ", nombre=" + nombre + ", descripcion=" + descripcion + ", subcategorias= [" + subcatString + "]]";
		
	}
}
