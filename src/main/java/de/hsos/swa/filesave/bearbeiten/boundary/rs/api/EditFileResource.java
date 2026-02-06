package de.hsos.swa.filesave.bearbeiten.boundary.rs.api;

import java.util.List;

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

import de.hsos.swa.filesave.bearbeiten.boundary.dto.FileDataReducedForDeleteDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.FileDataReducedForEditDTO;
import de.hsos.swa.filesave.bearbeiten.control.EditFileService;
import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.shared.securityAdapter.AccessChecker;
import de.hsos.swa.filesave.shared.securityAdapter.SecurityData;
import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/**
 * @author Chantal Westenberg
 */
@RequestScoped
@Path("/api/bearbeiten")
@SecurityRequirement(name = "Keycloak")
@Produces(MediaType.APPLICATION_JSON)
public class EditFileResource {
    @Context
    private UriInfo uriInfo;

    private EditFileService editFileService;
    private AccessChecker accessChecker;
    private final SecurityIdentity securityIdentity;

    @Inject
    public EditFileResource(EditFileService editFileService,
                            AccessChecker accessChecker,
                            SecurityIdentity securityIdentity){
        this.editFileService = editFileService;
        this.accessChecker = accessChecker;
        this.securityIdentity = securityIdentity;
    }

    /**
     * This method permits the user to change the tags of a file.
     * It is to note, that only existing Tags maybe added in this endpoint.
     * @param fileDataDTO
     * @return
     */
    @PUT
    @RolesAllowed({"user"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Retry( maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
        summary = "Updates the Tags of a File",
        description = "This Endpoint updates the Tag list associated with a file based on the Tag List send in the request body."
    )
    @APIResponses(
        value = { 
            @APIResponse(
                responseCode = "200",
                description = "Successfully updated tags",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = FileDataReducedForEditDTO.class))
            ),
            @APIResponse(
                responseCode = "400",
                description = "Invalid Id or Tag list",
                content = @Content(mediaType = "text/plain")
            ),
            @APIResponse(
                responseCode = "404",
                description = "No file could get identified by the data send in the request body",
                content = @Content(mediaType = "text/plain")
            ),
                @APIResponse(
                        responseCode = "403",
                        description = "Access denied",
                        content = @Content(mediaType = "text/plain")
                )
        }
    )
    @Counted(value = "tags_of_file_updated_total", description = "How many times did the Tags of a file get updated")
    @Timed(value = "tags_of_file_updated_time", description = "Time taken to update the tags of a file")
    public Response updateTags( @Parameter(description = "The data to identify the file and set the tags")
    @RequestBody @Valid FileDataReducedForEditDTO fileDataDTO){
       
        if(fileDataDTO == null){
             return Response.status(Response.Status.BAD_REQUEST)
            .entity("Fehlende Tag Daten").build();
        }

        if(fileDataDTO.filename() == null || fileDataDTO.filepath() == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalide Id Daten").build();
        }   
    
        if(fileDataDTO.tags() == null){
             return Response.status(Response.Status.BAD_REQUEST)
            .entity("Fehlende Tag Daten").build();
        }

        //Security Code start
        SecurityData securityData = new SecurityData(fileDataDTO.filename(),
        fileDataDTO.filepath(), securityIdentity.getPrincipal().getName());

        if(!accessChecker.hasAccess(securityData)){
            return Response.status(Response.Status.FORBIDDEN)
                       .build();
        }
        //Security Code end

        List<TagEntity> dataToPersist = FileDataReducedForEditDTO.toEntityList(fileDataDTO);

        FileDataEntity entity = this.editFileService.editTags(fileDataDTO.filename(), fileDataDTO.filepath(), dataToPersist);

        if(entity != null){
            return Response.ok().entity(FileDataReducedForEditDTO.toDTO(entity)).build();
        }

        return Response.status(Response.Status.NOT_FOUND).entity("Die Datei existiert nicht").build();
        
    }

    @DELETE
    @Consumes(MediaType.APPLICATION_JSON)
    @Timeout(500)
    @Fallback(fallbackMethod = "deleteFallback")
    @Operation(
        summary = "deletes a file",
        description = "This Endpoint deletes a file based on the identificators send in the request body."
    )
    @APIResponses(
        value = { 
            @APIResponse(
                responseCode = "404",
                description = "The file does not exist",
                content = @Content(
                    mediaType = "text/plain"
                )
            ),
            @APIResponse(
                responseCode = "400",
                description = "Missing or invalid Id Data",
                content = @Content(
                    mediaType = "text/plain"
                )
            ),
            @APIResponse(
                responseCode = "204",
                description = "Successfully deleted file"
            ),
                @APIResponse(
                        responseCode = "403",
                        description = "Access denied",
                        content = @Content(mediaType = "text/plain")
                )
        }
    )
    @Counted(value = "delete_file_total", description = "How many times did a file get deleted")
    @Timed(value = "delete_file_time", description = "Time taken to delete a file")
    public Response deleteFile(@Parameter(description = "The filename and filepath needed to identify the file") @RequestBody @Valid FileDataReducedForDeleteDTO fileData){
        if(fileData == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalide Id Daten").build();
        }
        if(fileData.filename() == null || fileData.filepath() == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalide Id Daten").build();
        }

        SecurityData securityData = new SecurityData(fileData.filename(),
                fileData.filepath(), securityIdentity.getPrincipal().getName());

        if(!accessChecker.hasAccess(securityData)){
            return Response.status(Response.Status.FORBIDDEN)
                    .build();
        }

        boolean deleted = this.editFileService.deleteFile(fileData.filename(), fileData.filepath());

        if(deleted){
            return Response.status(Response.Status.NO_CONTENT).build();
        }

        return Response.status(404).entity("File not found").build();
    }

    @Consumes(MediaType.APPLICATION_JSON)
    public Response deleteFallback(@Valid FileDataReducedForDeleteDTO fileData){
        return Response.status(Response.Status.SERVICE_UNAVAILABLE).entity("Service Unavailable, please try again later.").build();
    }

}
