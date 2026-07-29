package br.ufms.facom.showtime.api.resource;

import br.ufms.facom.showtime.api.dto.PublicRatingsDto;
import br.ufms.facom.showtime.application.usecase.ListPublicRatingsUseCase;

import io.quarkus.security.Authenticated;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/v1/titles/{titleId}/ratings")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
public class PublicRatingsResource {

    @Inject
    ListPublicRatingsUseCase listPublicRatingsUseCase;

    @GET
    public PublicRatingsDto ratings(@PathParam("titleId") String titleId) {
        return PublicRatingsDto.from(listPublicRatingsUseCase.execute(titleId));
    }
}
