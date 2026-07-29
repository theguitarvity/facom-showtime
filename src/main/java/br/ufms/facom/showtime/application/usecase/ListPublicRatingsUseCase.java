package br.ufms.facom.showtime.application.usecase;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

import br.ufms.facom.showtime.domain.title.TitleNotFoundException;
import br.ufms.facom.showtime.domain.title.TitleRepository;
import br.ufms.facom.showtime.domain.watch.Watch;
import br.ufms.facom.showtime.domain.watch.WatchRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** FR-012, FR-013: public reviews + average rating, computed on demand (research.md #3). */
@ApplicationScoped
public class ListPublicRatingsUseCase {

    @Inject
    TitleRepository titleRepository;

    @Inject
    WatchRepository watchRepository;

    public Result execute(String titleId) {
        if (!titleRepository.existsById(titleId)) {
            throw new TitleNotFoundException(titleId);
        }

        List<Watch> rated = watchRepository.findRatedByTitle(titleId);
        OptionalDouble average = rated.stream().mapToInt(Watch::getRating).average();

        return new Result(titleId, average.isPresent() ? Optional.of(average.getAsDouble()) : Optional.empty(), rated);
    }

    public record Result(String titleId, Optional<Double> averageRating, List<Watch> reviews) {
    }
}
