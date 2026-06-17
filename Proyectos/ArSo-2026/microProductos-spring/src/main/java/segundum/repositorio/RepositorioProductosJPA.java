package segundum.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import segundum.modelo.Producto;

@Repository
public interface RepositorioProductosJPA extends RepositorioProductos, JpaRepository<Producto, String > {

	@Query(" SELECT p "
	   	    + " FROM Producto p "
	   	    + " WHERE EXTRACT(YEAR FROM p.fechaPublicacion) = :anyo "
   	     	+ " AND EXTRACT(MONTH FROM p.fechaPublicacion) = :mes ")
	List<Producto> findByMesAndAnyo(@Param("mes") int mes, @Param("anyo") int anyo);

	
	@Query(value = " WITH RECURSIVE arbol AS ( "
			+ "    SELECT c.id "
			+ "    FROM categoria c "
			+ "    WHERE c.id= :categoriaId "
			+ "    UNION ALL "
			+ "    SELECT s.id_subcategoria "
			+ "    FROM subcategorias s "
			+ "    INNER JOIN arbol a ON s.id_categoria = a.id "
			+ " ) "
			+ " SELECT p.* "
			+ " FROM producto p "
			+ " WHERE (:categoriaId IS NULL OR p.id_categoria IN (SELECT id FROM arbol)) "
			+ "   AND (:precioTope IS NULL OR p.precio <= :precioTope) "
			+ "   AND (:descripcion IS NULL OR LOWER(p.descripcion) LIKE CONCAT('%', LOWER(:descripcion), '%')) "
			+ "   AND (:estadoId IS NULL OR "
			+ "         CASE p.estado "
			+ "        	   WHEN 'NUEVO' THEN 1 "
			+ "        	   WHEN 'COMO_NUEVO' THEN 2 "
			+ "            WHEN 'BUEN_ESTADO' THEN 3 "
			+ "            WHEN 'ACEPTABLE' THEN 4 "
			+ "            WHEN 'PARA_PIEZAS' THEN 5 "
			+ "            WHEN 'REPARAR' THEN 6 "
			+ "         END <= :estadoId "
			+ "       ) ", nativeQuery = true)
	List<Producto> findByFilters(@Param("categoriaId") String categoriaId, @Param("descripcion") String descripcion, @Param("estado") String estado, @Param("precioTope") String precio);
}


