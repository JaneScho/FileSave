package de.hsos.swa.filesave.bearbeiten.boundary.rs.api;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.microprofile.faulttolerance.Bulkhead;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagCollectionDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagInputDTO;
import de.hsos.swa.filesave.bearbeiten.control.TagService;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.shared.hateoas.LinkDTO;
import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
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

/**
 * @author Chantal Westenberg
 */
@RequestScoped
@Path("/api/tags")
@SecurityRequirement(name = "Keycloak")
@Produces(MediaType.APPLICATION_JSON)
public class TagsResource {

    @Context
    private UriInfo uriInfo;

    private TagService tagService;

    @Inject
    public TagsResource(TagService tagService){
        this.tagService = tagService;
    }

    /**
     * This method defines the REST-Endpoint used to search for Tags.
     * 
     * @param search the keyword for the search
     * @param limit the maximum amount of tags to return in the response
     * @return a List of tags found in the search represented in {@Link TagCollectionDTO}
     */
    @GET
    @Path("/search")
    @RolesAllowed({"user"})
    @Bulkhead(value = 5, waitingTaskQueue = 10)
    @Timeout(800)
    @Fallback( fallbackMethod = "searchFallback")
    @Operation(
        summary = "Returns a limited amount of Tags based on a search String",
        description = "This Endpoint returns a limited amount of Tags. The limit can be set via the query parameter 'limit' and is set to 10 by default. The Tags are filtered using a search String defined by the query parameter 'search'."
    )
    @APIResponses(
        value = { 
            @APIResponse(
                responseCode = "200",
                description = "Found matching Tags",
                content = @Content(
                    mediaType = "application/json", 
                    schema = @Schema(implementation = TagCollectionDTO.class))
            ),
            @APIResponse(
                responseCode = "400",
                description = "Invalid search String",
                content = @Content(
                    mediaType = "text/plain"
                )
            ),
            @APIResponse(
                responseCode = "204",
                description = "Could not find any matching Tags"
            ),
                @APIResponse(
                        responseCode = "403",
                        description = "Access denied",
                        content = @Content(mediaType = "text/plain")
                )
        }
    )
    @Counted(value = "tags_searched_total", description = "How many times did the Tags get searched")
    @Timed(value = "tags_searched_time", description = "Time taken to search tags")
    public Response searchTags(@Parameter(description= "String to search for Tags") 
                                    @QueryParam("search") String search,
                                @Parameter(description = "the maximum amount of matching Tags to return") 
                                    @QueryParam("limit") @DefaultValue("10") int limit){

        if(search == null){
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid search String").build();
        }
        List<TagEntity> tags = new ArrayList<>(this.tagService.searchTags(search, limit));

        if(tags.isEmpty()){
            return Response.status(Response.Status.NO_CONTENT).build();
        }

        List<TagDTO> tagDTOs = tags.stream()
        .map(tag -> {
            return TagDTO.toDTO(tag, List.of());
        }).toList();

        return Response.ok(new TagCollectionDTO(tagDTOs, List.of())).build();
    }

    /**
     * This method defines the fallback logic for a failed Request to the search Endpoint.
     * 
     * @param search the keyword for the search
     * @param limit the maximum amount of tags to return in the response
     * @return a List of the most resently added tags
     */
    public Response searchFallback(String search, int limit){
        List<TagEntity> recent = new ArrayList<>(this.tagService.getAllTags(limit, 0));
        List<TagDTO> recentDTOs = recent.stream()
        .map(tag -> {
            return TagDTO.toDTO(tag, List.of());
        }).toList();

        return Response.ok(new TagCollectionDTO(recentDTOs, List.of())).build();
    }

    /**
     * This method defines the REST-Enpoint used to return all persisted tags.
     * It is to note, that one request does not neceserally return all of the persisted tags
     * as paging is used to improve the performance.
     * 
     * @param limit the maximum amount of tags to return in the response
     * @param offset the offset used for paging
     * @return a List of the requested page of the tag list in the form of a {@Link TagCollection}
     */
    @GET
    @RolesAllowed({"user"})
    @Retry(maxRetries = 3)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
        summary = "Returns a limited list of Tags",
        description = "This Endpoint returns a limited amount of all Tags based on the limit and offset defined in the query parameters"
    )
    @APIResponses(
        value = { 
            @APIResponse(
                responseCode = "200",
                description = "Returns the defined part of the tags or an empty list, if no tags were created yet",
                content = @Content(
                    mediaType = "application/json", 
                    schema = @Schema(implementation = TagCollectionDTO.class))
            ),
                @APIResponse(
                        responseCode = "403",
                        description = "Access denied",
                        content = @Content(mediaType = "text/plain")
                )
        }
    )
    @Counted(value = "tags_getAll_total", description = "How many times did a list of the tags get requested")
    @Timed(value = "tags_getAll_time", description = "Time taken to return a list of tags")
    public Response getAllTags(@Parameter(description = "maximum amount of tags to return") 
                                    @QueryParam("limit") @DefaultValue("10") int limit,
                                @Parameter(description = "starting point of 'page' to return") 
                                    @QueryParam("offset") @DefaultValue("0") int offset){

        List<TagEntity> tags = new ArrayList<>(this.tagService.getAllTags(limit + 1, offset));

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
        List<TagDTO> tagDTOs = tags.stream()
        .map(tag -> {
            String selfHref = uriInfo.getBaseUriBuilder()
            .path(TagsResource.class)
            .path(tag.getTagInhalt().toString())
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

    /**
     * This method defines the REST-Endpoint used for GET requests on a single tag.
     * 
     * @param tagContent the content of the tag to return.
     * @return the found tag and it's data formated by {@Link TagDTO}
     */
    @GET
    @Path("/{tagContent}")
    @RolesAllowed({"user"})
    @Retry( maxRetries = 2 )
    @Operation(
        summary = "returns a single Tag",
        description = "This Endpoint returns a single Tag based on the Id defined in the path."
    )
    @APIResponses(
        value = { 
            @APIResponse(
                responseCode = "200",
                description = "Tag found",
                content = @Content(
                    mediaType = "application/json", 
                    schema = @Schema(implementation = TagDTO.class))
            ),
            @APIResponse(
                responseCode = "404",
                description = "No Tag found",
                content = @Content(mediaType = "text/plain")
            ),
                @APIResponse(
                        responseCode = "403",
                        description = "Access denied",
                        content = @Content(mediaType = "text/plain")
                )
        }
    )
    @Counted(value = "tag_return_total", description = "How many times did a tag get returned based on id")
    @Timed(value = "tag_return_time", description = "Time taken to return a tag based on id")
    public Response getTagById(@PathParam("tagContent") String tagContent){


        TagEntity tag = this.tagService.getTagById(tagContent);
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

    /**
     * This method defines the REST-Endpoint used to create new tags.
     * 
     * @param inputDTO the data of the tag to create formated in a {@Link TagInputDTO}
     * @return the created tag formated in a {@Link TagDTO}
     */
    @POST
    @RolesAllowed({"user"})
    @Consumes(MediaType.APPLICATION_JSON)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
        summary = "Creates a new Tag",
        description = "This Endpoint creates a new Tag containing the content send in the request body."
    )
    @APIResponses(
        value = { 
            @APIResponse(
                responseCode = "200",
                description = "Successfully created tag",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = TagDTO.class))
            ),
            @APIResponse(
                responseCode = "400",
                description = "Invalid Tag data",
                content = @Content(mediaType = "text/plain")
            ),
                @APIResponse(
                        responseCode = "403",
                        description = "Access denied",
                        content = @Content(mediaType = "text/plain")
                )
        }
    )
    @Counted(value = "tag_created_total", description = "How many times did a tag get created")
    @Timed(value = "tag_created_time", description = "Time taken to create a tag")
    public Response createTag(@Parameter(description = "the input data for the tag content") 
                                    @RequestBody @Valid TagInputDTO inputDTO){

        if(inputDTO == null || inputDTO.tagContent() == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalide Tag Daten").build();
        }

        TagEntity createdTag = this.tagService.createTag(inputDTO.tagContent());

        URI selfUri = uriInfo.getAbsolutePathBuilder()
                                .path(createdTag.getTagInhalt()+"")
                                .build();

         URI collectionUri = uriInfo.getBaseUriBuilder()
                                    .path(TagsResource.class)
                                    .build();

        List<LinkDTO> links = List.of(
            new LinkDTO("self", selfUri.toString(), "GET"),
            new LinkDTO("all-tags", collectionUri.toString(), "GET")

        );
        return Response.created(selfUri)
        .entity(TagDTO.toDTO(createdTag, links)).build();
    }

}
