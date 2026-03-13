package be.kdg.realestate.repository.springDataJpa.adapter;

import be.kdg.realestate.business.domain.AppUser;
import be.kdg.realestate.repository.AppUserRepository;
import be.kdg.realestate.repository.springDataJpa.AppUserJpaRepository;
import org.springframework.stereotype.*;

import java.util.Optional;

@Repository
public class AppUserRepositoryAdapter implements AppUserRepository {

    private final AppUserJpaRepository jpa;

    public AppUserRepositoryAdapter(AppUserJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<AppUser> findByUsername(String username) {
        return jpa.findByUsername(username);
    }

    @Override
    public AppUser save(AppUser user) {
        return jpa.save(user);
    }
}