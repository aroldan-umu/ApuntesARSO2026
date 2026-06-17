package segundum.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.persistence.AttributeOverride;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Column;

import repositorio.Identificable;

@Entity
public class Producto implements Identificable {

	@Id
	@GeneratedValue(strategy = GenerationType.TABLE)	// no puede ser IDENTITY porque id es de tipo String
	private String id;
	private String titulo;
	@Lob
	private String descripcion;
	private float precio;
	@Enumerated(EnumType.STRING)
	private EstadoProducto estado;
	@Column(name="FECHA_PUBLICACION", columnDefinition = "DATE")
	private LocalDateTime fechaPublicacion;
	@ManyToOne
	@JoinColumn(name="ID_CATEGORIA")
	private Categoria categoria;
	private int visualizaciones;
	@Column(name="ENVIO_DISPONIBLE")
	private boolean envioDisponible;
	@Embedded
	@AttributeOverride(name = "descripcion", column = @Column(name = "LUGAR_RECOGIDA")) // el producto tiene descripción, la descripción del lugar debe llamarse de otra forma
	private LugarRecogida lugarRecogida;
	@ManyToOne
	@JoinColumn(name="ID_VENDEDOR")
	private Usuario vendedor;
	
	public Producto () { // POJO
		
	}
	
	public Producto(String titulo
				  , String descripcion
				  , float precio
				  , EstadoProducto estado
				  , LocalDateTime fechaPublicacion
				  , Categoria categoria
				  , int visualizaciones
				  , boolean envioDisponible
				  , LugarRecogida lugarRecogida
				  , Usuario vendedor) {
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.precio = precio;
		this.estado = estado;
		this.fechaPublicacion = fechaPublicacion;
		this.categoria = categoria;
		this.visualizaciones = visualizaciones;
		this.envioDisponible = envioDisponible;
		this.lugarRecogida = lugarRecogida;
		this.vendedor = vendedor;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public float getPrecio() {
		return precio;
	}

	public void setPrecio(float precio) {
		this.precio = precio;
	}

	public EstadoProducto getEstado() {
		return estado;
	}

	public void setEstado(EstadoProducto estado) {
		this.estado = estado;
	}
	
	public LocalDateTime getFechaPublicacion() {
		return fechaPublicacion;
	}

	public void setFechaPublicacion(LocalDateTime fechaPublicacion) {
		this.fechaPublicacion = fechaPublicacion;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	public int getVisualizaciones() {
		return visualizaciones;
	}

	public void setVisualizaciones(int visualizaciones) {
		this.visualizaciones = visualizaciones;
	}

	public boolean isEnvioDisponible() {
		return envioDisponible;
	}

	public void setEnvioDisponible(boolean envioDisponible) {
		this.envioDisponible = envioDisponible;
	}

	public LugarRecogida getLugarRecogida() {
		return lugarRecogida;
	}

	public void setLugarRecogida(LugarRecogida lugarRecogida) {
		this.lugarRecogida = lugarRecogida;
	}

	public Usuario getVendedor() {
		return vendedor;
	}

	public void setVendedor(Usuario vendedor) {
		this.vendedor = vendedor;
	}
	
	public void addVisualizacion() {
		this.visualizaciones++;
	}
	
	@Override
	public String toString() {
		
		DateTimeFormatter f = DateTimeFormatter.ofPattern("dd-MM-yyyy");	
		return "Producto [id=" + id 
					 + ", titulo=" + titulo 
					 + ", descripcion=" + descripcion 
					 + ", precio=" + String.valueOf(precio) 
					 + ", estado=" + estado.toString() 
					 + ", fechaPublicacion=" + String.valueOf(fechaPublicacion.format(f)) 
					 + ", categoria=" + categoria.getNombre()
					 + ", visualizaciones=" + String.valueOf(visualizaciones)
					 + ", envioDisponible=" + envioDisponible
					 + ", lugarRecogida=" + (lugarRecogida != null ? lugarRecogida.getDescripcion() : "Sin lugar de recogida")
					 + ", vendedor=" + vendedor.getNombre() + " " + vendedor.getApellidos() + "]";
	}
}
