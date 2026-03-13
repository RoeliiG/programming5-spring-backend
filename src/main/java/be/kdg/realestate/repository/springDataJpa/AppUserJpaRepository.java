package be.kdg.realestate.repository.springDataJpa;

import be.kdg.realestate.business.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AppUserJpaRepository extends JpaRepository<AppUser, Integer> {
    Optional<AppUser> findByUsername(String username);
}