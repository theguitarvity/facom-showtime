package br.ufms.facom.showtime.api.resource;

import br.ufms.facom.showtime.api.dto.WatchDto;
import br.ufms.facom.showtime.application.usecase.MarkTitleAsWatchedUseCase;

import io.quarkus.security.Authenticated;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/v1/titles/{titleId}/watch")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
public class WatchResource {

    @Inject
    MarkTitleAsWatchedUseCase markTitleAsWatchedUseCase;

    @POST
    public WatchDto markAsWatched(@PathParam("titleId") String titleId) {
        return WatchDto.from(markTitleAsWatchedUseCase.execute(titleId));
    }
}
