package br.ufms.facom.showtime.api.resource;

import br.ufms.facom.showtime.api.dto.PagedResponseDto;
import br.ufms.facom.showtime.api.dto.WatchDto;
import br.ufms.facom.showtime.application.usecase.ListMyWatchesUseCase;

import io.quarkus.security.Authenticated;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/api/v1/users/me/watched")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject
    ListMyWatchesUseCase listMyWatchesUseCase;

    @GET
    public PagedResponseDto<WatchDto> myWatched(@QueryParam("page") Integer page, @QueryParam("size") Integer size) {
        return PagedResponseDto.of(listMyWatchesUseCase.execute(page, size), WatchDto::from);
    }
}
