package pe.utp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.utp.model.User;

public interface UserRepository extends JpaRepository <User, Long> {
	Optional<User> findByUsername(String username);
	boolean existsByUsername(String username);
}
