package segundum.repositorio;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

import org.eclipse.persistence.config.HintValues;
import org.eclipse.persistence.config.QueryHints;

import repositorio.RepositorioException;
import segundum.modelo.Categoria;
import utils.EntityManagerHelper;

public class RepositorioCategoriasAdHocJPA extends RepositorioCategoriasJPA implements RepositorioCategoriasAdHoc {

	/*
	public List<Categoria> getByIds(List<String> identifiers) throws RepositorioException {
        try {
            EntityManager em = EntityManagerHelper.getEntityManager();       
            
            Query query = em.createNamedQuery("Categoria.getByIds");	// Se crea una consulta nombrada getByIds definida en la clase Categoria
            
            query.setHint(QueryHints.REFRESH, HintValues.TRUE);             
            query.setParameter("ids", identifiers);

            return query.getResultList();
            
        } catch (RuntimeException e) {
            throw new RepositorioException("Error buscando todas las entidades por id",e);
            
        }
        finally {
            EntityManagerHelper.closeEntityManager();
            
        }
    }
	*/
	@Override
	public List<Categoria> getCategoriasRaiz() throws RepositorioException {
        try {
            EntityManager em = EntityManagerHelper.getEntityManager();       
            
            String queryString = "SELECT c "
            				   + "FROM Categoria c "
            				   + "WHERE c.id NOT IN ("
            				   + " SELECT s.id "
            				   + " FROM Categoria cc "
            				   + " INNER JOIN cc.subcategorias s"
            				   + ")";
            
            TypedQuery<Categoria> query = em.createQuery(queryString, Categoria.class);
            query.setHint(QueryHints.REFRESH, HintValues.TRUE);             

            return query.getResultList();
            
        } catch (RuntimeException e) {
            throw new RepositorioException("Error buscando categorias raiz",e);
            
        }
        finally {
            EntityManagerHelper.closeEntityManager();
            
        }
    }
	
}
