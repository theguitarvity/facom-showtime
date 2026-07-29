package br.ufms.facom.showtime.api.resource;

import br.ufms.facom.showtime.api.dto.RatingInputDto;
import br.ufms.facom.showtime.api.dto.WatchDto;
import br.ufms.facom.showtime.application.usecase.DeleteRatingUseCase;
import br.ufms.facom.showtime.application.usecase.RateTitleUseCase;

import io.quarkus.security.Authenticated;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/v1/titles/{titleId}/rating")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
public class RatingResource {

    @Inject
    RateTitleUseCase rateTitleUseCase;

    @Inject
    DeleteRatingUseCase deleteRatingUseCase;

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    public WatchDto rate(@PathParam("titleId") String titleId, RatingInputDto input) {
        return WatchDto.from(rateTitleUseCase.execute(titleId, input.rating(), input.review()));
    }

    @DELETE
    public Response delete(@PathParam("titleId") String titleId) {
        deleteRatingUseCase.execute(titleId);
        return Response.noContent().build();
    }
}
