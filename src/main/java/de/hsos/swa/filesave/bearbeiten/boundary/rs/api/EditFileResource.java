package de.hsos.swa.filesave.bearbeiten.boundary.rs.api;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.FileDataDTO;
import de.hsos.swa.filesave.bearbeiten.control.EditFileService;
import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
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
@Path("api/bearbeiten")
@Produces(MediaType.APPLICATION_JSON)
public class EditFileResource {
    @Context
    private UriInfo uriInfo;

    private EditFileService editFileService;

    @Inject
    public EditFileResource(EditFileService editFileService){
        this.editFileService = editFileService;
    }

    /**
     * This method permits the user to change the tags of a file.
     * It is to note, that only existing Tags maybe added in this endpoint.
     * @param filepath
     * @param filename
     * @param fileDataDTO
     * @return
     */
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateTags(/*@QueryParam("filepath") String filepath, 
    @QueryParam("filename") String filename,*/
    @RequestBody @Valid FileDataDTO fileDataDTO){
        /* 
        if(filename == null || filepath == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalide Id Daten").build();
        }
            */
        if(fileDataDTO == null){
             return Response.status(Response.Status.BAD_REQUEST)
            .entity("Fehlende Tag Daten").build();
        }

        if(fileDataDTO.filename() == null || fileDataDTO.filepath() == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalide Id Daten").build();
        }
            

        List<TagEntity> dataToPersist = FileDataDTO.toEntityList(fileDataDTO);
        if(dataToPersist.isEmpty()){
             return Response.status(Response.Status.BAD_REQUEST)
            .entity("Fehlende Tag Daten").build();
        }

        FileDataEntity entity = this.editFileService.editTags(fileDataDTO.filename(), fileDataDTO.filepath(), dataToPersist);

        if(entity != null){
            return Response.ok().entity(FileDataDTO.toDTO(entity, uriInfo)).build();
        }

        return Response.status(Response.Status.NOT_FOUND).build();
        
    }

    @DELETE
    public Response removeTag(@QueryParam("filepath") String filepath, @QueryParam("filename") String filename){
        if(filename == null || filepath == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalide Id Daten").build();
        }

        boolean deleted = this.editFileService.deleteFile(filename, filepath);

        if(deleted){
            return Response.status(Response.Status.NO_CONTENT).build();
        }

        return Response.status(Response.Status.NOT_MODIFIED).build();
    }

}
