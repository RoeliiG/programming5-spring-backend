package be.kdg.realestate.repository;

import be.kdg.realestate.business.domain.AppUser;
import java.util.Optional;

public interface AppUserRepository {
    Optional<AppUser> findByUsername(String username);
    AppUser save(AppUser user);
}