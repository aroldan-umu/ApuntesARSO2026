package segundum.repositorio;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

import org.eclipse.persistence.config.HintValues;
import org.eclipse.persistence.config.QueryHints;

import repositorio.RepositorioException;
import segundum.modelo.Usuario;
import utils.EntityManagerHelper;

public class RepositorioUsuariosAdHocJPA extends RepositorioUsuariosJPA implements RepositorioUsuariosAdHoc {

	@Override
	public Usuario getByEmail(String email) throws RepositorioException {

		if (email == null || email.isBlank()) {
			throw new RepositorioException("email: no debe ser nulo ni vacio");
		}
	
		try {
            EntityManager em = EntityManagerHelper.getEntityManager();       
            
            String queryString = "SELECT u "
            				   + "FROM Usuario u "
            				   + "WHERE u.email = :email";
            
            TypedQuery<Usuario> query = em.createQuery(queryString, Usuario.class);
            query.setParameter("email", email);
            query.setHint(QueryHints.REFRESH, HintValues.TRUE);             

            List<Usuario> listaUsuarios = query.getResultList();
            
            switch(listaUsuarios.size()) {
	            case 0:
	            	return null;
	            case 1:
	            	return listaUsuarios.get(0);
	            default: 
	            	throw new RepositorioException("Error buscando el usuario por email duplicado " + query.getResultList().size() + " veces");
            }
        } catch (RuntimeException e) {
            throw new RepositorioException("Error buscando el usuario por email",e);

        }
        finally {
            EntityManagerHelper.closeEntityManager();
            
        }
	}
}