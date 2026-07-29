package br.ufms.facom.showtime.infrastructure.security.jwt;

import org.eclipse.microprofile.jwt.JsonWebToken;

import br.ufms.facom.showtime.application.usecase.CurrentUserProvider;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@RequestScoped
public class JwtIdentityProvider implements CurrentUserProvider {

    @Inject
    JsonWebToken jwt;

    @Override
    public String userId() {
        return jwt.getSubject();
    }

    @Override
    public String displayName() {
        String name = jwt.getClaim("name");
        if (name == null || name.isBlank()) {
            throw new IllegalStateException("JWT is missing the required 'name' claim");
        }
        return name;
    }
}
