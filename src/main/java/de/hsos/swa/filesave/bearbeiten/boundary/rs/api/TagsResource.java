package de.hsos.swa.filesave.bearbeiten.boundary.rs.api;

import java.net.URI;
import java.util.Collection;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagDTO;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagRepoInterface;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RequestScoped
@Path("/api/tags")
@Produces(MediaType.APPLICATION_JSON)
public class TagsResource {

    private TagRepoInterface tagRepo;

    @Inject
    public TagsResource(TagRepoInterface tagRepo){
        this.tagRepo = tagRepo;
    }

    @GET
    public Response getAllTags(){
        Collection<TagEntity> tags = tagRepo.getAllTags();
        if(tags.isEmpty()){
            return Response.status(Response.Status.NO_CONTENT)
            .entity("Aktuell können keine Tags übergeben werden").build();
        }

        Collection<TagDTO> tagDTOs = tags.stream()
        .map(TagDTO::toDTO).toList();

        return Response.ok(tagDTOs).build();
    }

    @GET
    @Path("/{id}")
    public Response getTagById(@PathParam("id") Long id){

        TagEntity tag = tagRepo.getTagById(id);
        if(tag == null){
            return Response.status(Response.Status.NOT_FOUND)
            .entity("Es gibt keinen Tag mit dieser Id").build();
        }

        TagDTO tagDTO = TagDTO.toDTO(tag);
        return Response.ok(tagDTO).build();
    }

    //TODO: Note: not sure, if using queryparam is the right choice
    //But also do not believe it would be useful to use a whole dto
    //If tags would get additional Info, I would switch to dto
    @POST
    public Response createTag(@QueryParam("tagContent") String tagContent){
        if(tagContent == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalide Tag Daten").build();
        }

        TagEntity createdTag = tagRepo.createTag(tagContent);

        return Response.created(URI.create("/api/tags/" + createdTag.getId()))
        .entity(TagDTO.toDTO(createdTag)).build();
    }

}
