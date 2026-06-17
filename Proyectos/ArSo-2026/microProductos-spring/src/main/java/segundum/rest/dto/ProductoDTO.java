package segundum.rest.dto;

import java.time.format.DateTimeFormatter;

import segundum.modelo.Producto;

public class ProductoDTO {

	private String id;
	private String titulo;
	private String descripcion;
	private String precio;
	private String estado;
	private String fechaPublicacion;
	private String categoriaId;
	private String visualizaciones;
	private String envioDisponible;
	private String lugarRecogida;
	private String vendedorId;
	
	public ProductoDTO() {}// POJO
	
	public ProductoDTO(String id
					 , String titulo
				  	 , String descripcion
				  	 , String precio
				     , String estado
				     , String fechaPublicacion
				     , String categoriaId
				     , String visualizaciones
				     , String envioDisponible
				     , String lugarRecogida
				     , String vendedorId) {
		this.id = id;
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.precio = precio;
		this.estado = estado;
		this.fechaPublicacion = fechaPublicacion;
		this.categoriaId = categoriaId;
		this.visualizaciones = visualizaciones;
		this.envioDisponible = envioDisponible;
		this.lugarRecogida = lugarRecogida;
		this.vendedorId = vendedorId;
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

	public String getPrecio() {
		return precio;
	}

	public void setPrecio(String precio) {
		this.precio = precio;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}
	
	public String getFechaPublicacion() {
		return fechaPublicacion;
	}

	public void setFechaPublicacion(String fechaPublicacion) {
		this.fechaPublicacion = fechaPublicacion;
	}

	public String getCategoriaId() {
		return categoriaId;
	}

	public void setCategoriaId(String categoriaId) {
		this.categoriaId = categoriaId;
	}

	public String getVisualizaciones() {
		return visualizaciones;
	}

	public void setVisualizaciones(String visualizaciones) {
		this.visualizaciones = visualizaciones;
	}

	public String isEnvioDisponible() {
		return envioDisponible;
	}

	public void setEnvioDisponible(String envioDisponible) {
		this.envioDisponible = envioDisponible;
	}

	public String getLugarRecogida() {
		return lugarRecogida;
	}

	public void setLugarRecogida(String lugarRecogida) {
		this.lugarRecogida = lugarRecogida;
	}

	public String getVendedorId() {
		return vendedorId;
	}

	public void setVendedorId(String vendedorId) {
		this.vendedorId = vendedorId;
	}
	
	@Override
	public String toString() {
		
		return "ProductoDTO [id=" + id 
					 + ", titulo=" + titulo 
					 + ", descripcion=" + descripcion 
					 + ", precio=" + precio
					 + ", estado=" + estado
					 + ", fechaPublicacion=" + fechaPublicacion
					 + ", categoriaId=" + categoriaId
					 + ", visualizaciones=" + visualizaciones
					 + ", envioDisponible=" + envioDisponible
					 + ", lugarRecogida=" + lugarRecogida
					 + ", vendedor=" + vendedorId + "]";
	}
	
    public static ProductoDTO fromEntity(Producto producto) {
    	DateTimeFormatter f = DateTimeFormatter.ofPattern("dd-MM-yyyy");	
        return new ProductoDTO(producto.getId(), 
        					   producto.getTitulo(),
        					   producto.getDescripcion(),
        					   String.valueOf(producto.getPrecio()), 
        					   producto.getEstado().toString(),
        					   String.valueOf(producto.getFechaPublicacion().format(f)),
        					   producto.getCategoria().getId(),
        					   String.valueOf(producto.getVisualizaciones()),
        					   String.valueOf(producto.isEnvioDisponible()),
        					   producto.getLugarRecogida().getDescripcion(),
        					   producto.getVendedor().getId());
    }
    
}