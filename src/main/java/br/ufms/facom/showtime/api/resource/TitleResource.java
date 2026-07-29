package br.ufms.facom.showtime.api.resource;

import br.ufms.facom.showtime.api.dto.PagedResponseDto;
import br.ufms.facom.showtime.api.dto.TitleDto;
import br.ufms.facom.showtime.application.usecase.GetTitleDetailUseCase;
import br.ufms.facom.showtime.application.usecase.SearchCatalogUseCase;
import br.ufms.facom.showtime.domain.title.TitleType;

import io.quarkus.security.Authenticated;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/api/v1/titles")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
public class TitleResource {

    @Inject
    SearchCatalogUseCase searchCatalogUseCase;

    @Inject
    GetTitleDetailUseCase getTitleDetailUseCase;

    @GET
    public PagedResponseDto<TitleDto> search(@QueryParam("q") String query, @QueryParam("type") String type,
            @QueryParam("genre") String genre, @QueryParam("page") Integer page, @QueryParam("size") Integer size) {
        TitleType titleType = type == null || type.isBlank() ? null : TitleType.valueOf(type);
        return PagedResponseDto.of(searchCatalogUseCase.execute(query, titleType, genre, page, size), TitleDto::from);
    }

    @GET
    @Path("/{titleId}")
    public TitleDto detail(@PathParam("titleId") String titleId) {
        return TitleDto.from(getTitleDetailUseCase.execute(titleId));
    }
}
