package segundum.servicio;

import java.util.List;

import repositorio.EntidadNoEncontrada;
import segundum.modelo.Categoria;

public interface IServicioCategorias {

	//String crear(String id, String nombre, String descripcion, String ruta, LinkedList<Categoria> subcategorias) throws RepositorioException;
	
	
	
	/*
	 * Cargar jerarquía de categorías:
	 *  - Recibe la ruta de un fichero xml con toda la información de una jerarquía de categorías 
	 *    (categoría principal y sus subcategorías). 
	 *  - Procesa el fichero xml y almacena toda la jerarquía de la categoría principal y sus subcategorías. 
	 *  - Este método no debe cargar categorías principales que ya existan en el sistema.
	 */
	String crearJerarquia(String fichero);
	
	/*
	 * Modificar una categoría:
	 *  - Permite añadir o cambiar la descripción de una categoría. 
	 *  - Recibe el identificador de la categoría y el nuevo texto de descripción.
	 */
	String modificarCategoria(String id, String descripcion) throws EntidadNoEncontrada;
	
	/*
	 * Recuperar categorías raíz. 
	 *  - Devuelve un listado con todas las categorías que son raíz en la jerarquía, es decir, 
	 *    aquellas que no son subcategoría de ninguna otra.
	 */
	List<Categoria> getCategoriasRaiz();
	
	/*
	 * Recuperar descendientes de una categoría. 
	 *  - Recibe el identificador de una categoría como parámetro y devuelve un listado con todas 
	 *    las categorías (inmediatas) que son subcategorías de esta.
	 */
	List<Categoria> getSubcategorias(String id) throws EntidadNoEncontrada;
	
	/*
	 * Recuperación individual de categoría:
	 *  - Recibe el identificador de una categoría como parámetro y devuelve la categoría asociada a ese id.
	 */
	Categoria obtenerCategoria(String categoriaId) throws EntidadNoEncontrada;
}
