package br.ufms.facom.showtime.api.dto;

import java.util.List;

import br.ufms.facom.showtime.application.usecase.ListPublicRatingsUseCase.Result;
import br.ufms.facom.showtime.domain.watch.Watch;

public record PublicRatingsDto(String titleId, Double averageRating, List<ReviewDto> reviews) {

    public static PublicRatingsDto from(Result result) {
        List<ReviewDto> reviews = result.reviews().stream().map(ReviewDto::from).toList();
        return new PublicRatingsDto(result.titleId(), result.averageRating().orElse(null), reviews);
    }

    public record ReviewDto(String reviewerDisplayName, Integer rating, String review, String updatedAt) {

        public static ReviewDto from(Watch watch) {
            return new ReviewDto(watch.getReviewerDisplayName(), watch.getRating(), watch.getReview(),
                    watch.getUpdatedAt().toString());
        }
    }
}
