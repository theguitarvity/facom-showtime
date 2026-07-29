package br.ufms.facom.showtime.application.usecase;

/**
 * Identity of the authenticated caller, as needed by use cases. Implemented
 * by infrastructure (JWT claim extraction) — use cases depend only on this
 * abstraction, never on the JWT library directly.
 */
public interface CurrentUserProvider {

    String userId();

    /** Display name for public attribution (research.md #4) — never email/sub. */
    String displayName();
}
