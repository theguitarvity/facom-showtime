package br.ufms.facom.showtime.api.dto;

import br.ufms.facom.showtime.domain.watch.Watch;

public record WatchDto(String titleId, String userId, String watchedAt, Integer rating, String review,
        String updatedAt) {

    public static WatchDto from(Watch watch) {
        return new WatchDto(
                watch.getTitleId(),
                watch.getUserId(),
                watch.getWatchedAt().toString(),
                watch.getRating(),
                watch.getReview(),
                watch.getUpdatedAt().toString());
    }
}
