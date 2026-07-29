package br.ufms.facom.showtime.application.usecase;

import br.ufms.facom.showtime.domain.title.Title;
import br.ufms.facom.showtime.domain.title.TitleNotFoundException;
import br.ufms.facom.showtime.domain.title.TitleRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** FR-002: title detail. */
@ApplicationScoped
public class GetTitleDetailUseCase {

    @Inject
    TitleRepository titleRepository;

    public Title execute(String titleId) {
        return titleRepository.findById(titleId).orElseThrow(() -> new TitleNotFoundException(titleId));
    }
}
