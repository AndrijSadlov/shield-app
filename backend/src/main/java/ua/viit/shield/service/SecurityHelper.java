package ua.viit.shield.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import ua.viit.shield.model.AccessSystem;
import ua.viit.shield.model.User;
import ua.viit.shield.repository.AccessSystemRepository;
import ua.viit.shield.security.UserDetailsImpl;

@Component
@RequiredArgsConstructor
public class SecurityHelper {

    private final AccessSystemRepository systemRepository;

    public User currentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetailsImpl ud) return ud.getUser();
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Не авторизовано");
    }

    public AccessSystem ownedSystem(Long systemId) {
        User user = currentUser();
        return systemRepository.findByIdAndOwner(systemId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Систему не знайдено"));
    }
}
