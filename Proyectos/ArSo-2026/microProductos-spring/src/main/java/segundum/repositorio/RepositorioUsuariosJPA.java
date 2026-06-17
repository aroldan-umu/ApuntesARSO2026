package segundum.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import segundum.modelo.Usuario;

@Repository
public interface RepositorioUsuariosJPA extends RepositorioUsuarios, JpaRepository<Usuario, String> {
	
	// IMPLEMENTACIÓN AUTOMÁTICA
	// public Optional<Usuario> findByEmail(String email);
}
