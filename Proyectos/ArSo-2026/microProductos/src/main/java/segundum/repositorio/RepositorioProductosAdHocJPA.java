package segundum.repositorio;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

import org.eclipse.persistence.config.HintValues;
import org.eclipse.persistence.config.QueryHints;

import repositorio.RepositorioException;
import segundum.modelo.EstadoProducto;
import segundum.modelo.Producto;
import utils.EntityManagerHelper;

public class RepositorioProductosAdHocJPA extends RepositorioProductosJPA implements RepositorioProductosAdHoc {

	@Override
	public List<Producto> getByMonth(int mes, int anio) throws RepositorioException {
        try {
            EntityManager em = EntityManagerHelper.getEntityManager();       
            
            String queryString = "SELECT p " +
			            	     "FROM Producto p " +
			            	     "WHERE EXTRACT(YEAR FROM p.fechaPublicacion) = :anio " +
			            	     "AND EXTRACT(MONTH FROM p.fechaPublicacion) = :mes";
            
            TypedQuery<Producto> query = em.createQuery(queryString, Producto.class);
            query.setParameter("anio", anio);
            query.setParameter("mes", mes);
            query.setHint(QueryHints.REFRESH, HintValues.TRUE);             

            return query.getResultList();
            
        } catch (RuntimeException e) {
            throw new RepositorioException("Error buscando productos por mes",e);
            
        }
        finally {
            EntityManagerHelper.closeEntityManager();
            
        }
    }

	@SuppressWarnings("unchecked")
	@Override
	public List<Producto> getByFilters(String categoriaId, String descripcion, String estado, String precio)
			throws RepositorioException {

        try {
            EntityManager em = EntityManagerHelper.getEntityManager();       
            
            Double precioTope = null;
            if (precio != null) {
            	precioTope = Double.valueOf(precio);
            }
            
			Integer estadoId = null;
			if (estado != null) {
				estadoId = EstadoProducto.valueOf(estado).getNivel();
			}

			// recorremos el árbol de forma recursiva para encontrar todas las subcategorías de categoriaId
			String queryString =  " WITH RECURSIVE arbol AS ( "
								+ "    SELECT c.id "
								+ "    FROM categoria c "
								+ "    WHERE c.id= ? "
								+ "    UNION ALL "
								+ "    SELECT s.id_subcategoria "
								+ "    FROM subcategorias s "
								+ "    INNER JOIN arbol a ON s.id_categoria = a.id "
								+ " ) "
								+ " SELECT p.* "
								+ " FROM producto p "
								+ " WHERE (? IS NULL OR p.id_categoria IN (SELECT id FROM arbol)) "
								+ "   AND (? IS NULL OR p.precio <= ?) "
								+ "   AND (? IS NULL OR LOWER(p.descripcion) LIKE CONCAT('%', LOWER(?), '%')) "
								+ "   AND (? IS NULL OR "
								+ "         CASE p.estado "
								+ "        	   WHEN 'NUEVO' THEN 1 "
								+ "        	   WHEN 'COMO_NUEVO' THEN 2 "
								+ "            WHEN 'BUEN_ESTADO' THEN 3 "
								+ "            WHEN 'ACEPTABLE' THEN 4 "
								+ "            WHEN 'PARA_PIEZAS' THEN 5 "
								+ "            WHEN 'REPARAR' THEN 6 "
								+ "         END <= ? "
								+ "       ) ";

            Query query = em.createNativeQuery(queryString, Producto.class);
            query.setParameter(1, categoriaId);
            query.setParameter(2, categoriaId);
            query.setParameter(3, precioTope);			// Se pasa como Double, no como String
            query.setParameter(4, precioTope);			// Se pasa como Double, no como String
            query.setParameter(5, descripcion);
            query.setParameter(6, descripcion);
            query.setParameter(7, estadoId);			// Se pasa como Integer, no como String
            query.setParameter(8, estadoId);			// Se pasa como Integer, no como String
            query.setHint(QueryHints.REFRESH, HintValues.TRUE);             

            return (List<Producto>) query.getResultList();
            
        } catch (RuntimeException e) {
            throw new RepositorioException("Error al filtrar los productos",e);
            
        }
        finally {
            EntityManagerHelper.closeEntityManager();
            
        }	
	}
}
