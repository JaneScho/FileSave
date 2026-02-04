package de.hsos.swa.filesave.bearbeiten.boundary.rs.api;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.LinkDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagInputDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagCollectionDTO;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagRepoInterface;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.DefaultValue;

@RequestScoped
@Path("/api/tags")
@Produces(MediaType.APPLICATION_JSON)
public class TagsResource {

    @Context
    private UriInfo uriInfo;

    private TagRepoInterface tagRepo;

    @Inject
    public TagsResource(TagRepoInterface tagRepo){
        this.tagRepo = tagRepo;
    }

    @GET
    @Path("/search")
    public Response searchTags(@QueryParam("search") String search,
    @QueryParam("limit") @DefaultValue("10") int limit){
        List<TagEntity> tags = new ArrayList<>(tagRepo.searchTags(search, limit));

        if(tags.isEmpty()){
            List<LinkDTO> links = List.of();
            return Response
            .ok(new TagCollectionDTO(Collections.emptyList(), links)).build();
        }

        Collection<TagDTO> tagDTOs = tags.stream()
        .map(tag -> {
            return TagDTO.toDTO(tag, List.of());
        }).toList();

        List<LinkDTO> collectionLinks = List.of(
            new LinkDTO("get-AllTags", uriInfo.getRequestUri().toString(), "GET"),
            new LinkDTO("create", uriInfo.getRequestUri().toString(), "POST")
        );

        return Response.ok(new TagCollectionDTO(tagDTOs, collectionLinks)).build();
    }

    @GET
    public Response getAllTags(@QueryParam("limit") @DefaultValue("10") int limit,
    @QueryParam("offset") @DefaultValue("0") int offset){
        List<TagEntity> tags = new ArrayList<>(tagRepo.getAllTags(limit + 1, offset));

        boolean hasNextPage = tags.size() > limit;

        if(hasNextPage){
            tags.remove(tags.size() - 1);
        }

        if(tags.isEmpty()){
            List<LinkDTO> links = List.of(
                new LinkDTO("create", uriInfo.getRequestUri().toString(), "POST")
            );
            return Response
            .ok(new TagCollectionDTO(Collections.emptyList(), links)).build();
        }
        Collection<TagDTO> tagDTOs = tags.stream()
        .map(tag -> {
            String selfHref = uriInfo.getBaseUriBuilder()
            .path(TagsResource.class)
            .path(tag.getId()+"")
            .build().toString();

            List<LinkDTO> tagLinks = List.of(
                new LinkDTO("self", selfHref, "GET")
            );
            return TagDTO.toDTO(tag, tagLinks);
        }).toList();

        

        List<LinkDTO> collectionLinks = List.of(
            new LinkDTO("self", uriInfo.getRequestUri().toString(), "GET"),
            new LinkDTO("create", uriInfo.getRequestUri().toString(), "POST")
        );

        if(hasNextPage){
            String baseUri = uriInfo.getRequestUriBuilder()
                                    .replaceQueryParam("limit", limit)
                                    .replaceQueryParam("offset", offset + limit)
                                    .build().toString();
            collectionLinks.add(new LinkDTO("next", baseUri, "GET"));
        }

        return Response.ok(new TagCollectionDTO(tagDTOs, collectionLinks)).build();
    }

    @GET
    @Path("/{id}")
    public Response getTagById(@PathParam("id") Long id){

        TagEntity tag = tagRepo.getTagById(id);
        if(tag == null){
            return Response.status(Response.Status.NOT_FOUND)
            .entity("Es gibt keinen Tag mit dieser Id").build();
        }

        URI selfUri = uriInfo.getAbsolutePathBuilder().build();
        URI collectionUri = uriInfo.getBaseUriBuilder()
        .path(TagsResource.class)
        .build();

        List<LinkDTO> links = List.of(
            new LinkDTO("self", selfUri.toString(), "GET"),
            new LinkDTO("all-tags", collectionUri.toString(), "GET")
        );

        TagDTO tagDTO = TagDTO.toDTO(tag, links);
        return Response.ok(tagDTO).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createTag(@RequestBody @Valid TagInputDTO inputDTO){
        if(inputDTO == null || inputDTO.tagContent() == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalide Tag Daten").build();
        }

        TagEntity createdTag = tagRepo.createTag(inputDTO.tagContent());

        URI selfUri = uriInfo.getAbsolutePathBuilder()
        .path(createdTag.getId()+"").build();

        List<LinkDTO> links = List.of(
            new LinkDTO("self", selfUri.toString(), "GET")
        );
        return Response.created(selfUri)
        .entity(TagDTO.toDTO(createdTag, links)).build();
    }

}
