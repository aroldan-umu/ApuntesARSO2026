package segundum.servicio;

import java.util.List;

import repositorio.EntidadNoEncontrada;
import repositorio.RepositorioException;
import segundum.modelo.Producto;

public interface IServicioProductos {

	/*
	 * Alta de un producto.
	 *  - Recibe la siguiente información:
	 *     (Requerido) Título
	 *     (Requerido) Descripción
	 *     (Requerido) Precio
	 *     (Requerido) Estado
	 *     (Requerido) Identificador de categoría
	 *     (Requerido) Envío disponible
	 *     (Requerido) Identificador del usuario vendedor
	 *  - La aplicación proporcionará un identificador único al producto que se creará 
	 *    con fecha de publicación la fecha y hora actual. 
	 *  - La operación retorna el identificador del nuevo producto creado.
	 */
	String altaProducto(String titulo
					  , String descripcion
					  , float precio
					  , String estado
			   		  , String categoriaId
			   		  , boolean envioDisponible
			   		  , String vendedorId) throws RepositorioException;
	
	/*
	 * Asignar lugar de recogida. 
	 *  - Esta operación recibe como parámetros:
	 *     (Requerido) Identificador de un producto
	 *     (Requerido) Longitud
	 *     (Requerido) Latitud
	 *     (Requerido) Descripción del lugar de recogida. 
	 *  - Como resultado establece el lugar de recogida del producto.
	 */
	void asignarLugarRecogida(String idProducto, String descripcion, double longitud, double latitud) throws RepositorioException, EntidadNoEncontrada;
	
	/*
	 * Modificar datos de un producto. 
	 *  - Esta operación permite modificar 
	 *     (Requerido) Identificador del producto
	 *     (Opcional) Precio
	 *     (Opcional) Descripción del producto
	 */
	void modificarProducto(String productoId
						 , Float precio
						 , String descripcion
						 ) throws RepositorioException, EntidadNoEncontrada;
	
	/*
	 * Añadir visualización. 
	 *  - Esta operación incrementa el contador de visualizaciones de un producto. 
	 *  - Recibe como parámetro:
	 *     (Requerido) Identificador del producto
	 *  - Como resultado, las visualizaciones del producto se incrementan a uno.
	 */
	void addVisualizacion(String productoId) throws RepositorioException, EntidadNoEncontrada;
	
	/*
	 * Historial del mes. 
	 *  - Esta operación recibe como parámetros:
	 *     (Requerido) mes 
	 *     (Requerido) año
	 *  - La operación devuelve un listado resumen de los productos a la venta 
	 *    durante ese mes ordenados de mayor a menor número de visualizaciones. 
	 *  - El resumen de los productos debe indicar:
	 *     Identificador
	 *     Título
	 *     Precio
	 *     Fecha de publicación
	 *     Nombre de categoría
	 *     Número de visualizaciones
	 */
	List<String> resumenMensual(String mes
							  , String anio) throws RepositorioException;
	
	/*
	 * Buscar productos a la venta.
	 *  - Esta operación recibe como parámetros:
	 *     (Opcional) Identificador de categoría
	 *     (Opcional) Texto con la descripción
	 *     (Opcional) Estado
	 *     (Opcional) Precio máximo
	 *  - Devuelve un listado de productos que están a la venta en esa categoría o en alguna categoría
	 *    que sea descendiente de esta (directa o no), cuyo precio sea menor o igual al indicado, cuyo
	 * 	  estado sea igual o mejor al especificado y que contenga el texto en su descripción. 
 	 *  - El orden de los estados de mejor a peor es: nuevo > como nuevo > buen estado > aceptable > para piezas o reparar 
	 */
	List<Producto> buscarProductos(String categoriaId
								 , String descripcion
								 , String estado
								 , String precio) throws RepositorioException;
	
	
}