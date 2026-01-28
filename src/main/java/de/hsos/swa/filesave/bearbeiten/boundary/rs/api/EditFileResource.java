package de.hsos.swa.filesave.bearbeiten.boundary.rs.api;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;

@RequestScoped
@Path("api/files/{filename}/bearbeiten")
public class EditFileResource {

    //TODO: GetAll Tags
    //TODO: addNewTag
    //TODO: addExistingTag

    @POST
    public Response addNewTag(@QueryParam("tagContent") String tagContent){
        if(tagContent == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalide Tag Daten").build();
        }

        //Check, if already exist
        //TODO: create Tag
        //TODO: add Tag to fileData

        return Response.ok().build();
    }

    @DELETE
    //TODO add Path
    public Response removeTag(@QueryParam("removeId") Long removeId){
        if(removeId == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalide Tag Id").build();
        }

        //TODO: remove

        return Response.ok().build(); //TODO: add updated FileData DTO
    }

}
