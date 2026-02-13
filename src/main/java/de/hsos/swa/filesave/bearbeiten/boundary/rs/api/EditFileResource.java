package de.hsos.swa.filesave.bearbeiten.boundary.rs.api;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.EditFileDataResponseDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagInputDTO;
import de.hsos.swa.filesave.bearbeiten.control.EditFileService;
import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.shared.hateoas.LinkDTO;
import de.hsos.swa.filesave.shared.hateoas.LinkGeneratorService;
import de.hsos.swa.filesave.shared.securityAdapter.AccessChecker;
import de.hsos.swa.filesave.shared.securityAdapter.SecurityData;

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

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;

import io.quarkus.security.identity.SecurityIdentity;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.SystemException;
import jakarta.transaction.UserTransaction;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/**
 * @author Chantal Westenberg & refactoring Jannes Schophuis
 */
@RequestScoped
@Path("/api/bearbeiten")
@SecurityRequirement(name = "Keycloak")
@Produces(MediaType.APPLICATION_JSON)
public class EditFileResource {

    @Context
    private UriInfo uriInfo;

    private UserTransaction tm;
    private final EditFileService editFileService;
    private final AccessChecker accessChecker;
    private final SecurityIdentity securityIdentity;

    @Inject
    public EditFileResource(EditFileService editFileService,
                            AccessChecker accessChecker,
                            SecurityIdentity securityIdentity,
                            UserTransaction userTransaction) {
        this.editFileService = editFileService;
        this.accessChecker = accessChecker;
        this.securityIdentity = securityIdentity;
        this.tm = userTransaction;
    }

    /**
     * This method defines the endpoint permitting the user to change the tags of a file in the folder filestorage/shared/ . 
     * It is to note, that not yet existing tags may also be included in the tag list, as the application 
     * will create them accordingly.
     * 
     * @param tagDTOs List of tags to be linked with the file
     * @param subPath The relative directory path of the file
     * @param filename the filename including the filetype extension
     * @return a JSON representation of the new FileData defined by {@Link EditFileDataResponseDTO.java}
     */
    @PUT
    @Path("shared/{filename}")
    @RolesAllowed({"user"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Retry(maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
            summary = "Updates the Tags of a File placed inside the share directory.",
            description = "This Endpoint updates the Tag list associated with a file based on the Tag List send in the request body."
    )
    @APIResponses(
            value = {
                @APIResponse(
                        responseCode = "200",
                        description = "Successfully updated tags",
                        content = @Content(mediaType = "application/json", schema = @Schema(implementation = EditFileDataResponseDTO.class))
                ),
                @APIResponse(
                        responseCode = "400",
                        description = "Invalid Id or Tag list",
                        content = @Content(mediaType = "text/plain")
                ),
                @APIResponse(
                        responseCode = "404",
                        description = "No file could get identified by the data send in the Path and Query params",
                        content = @Content(mediaType = "text/plain")
                ),
                @APIResponse(
                        responseCode = "403",
                        description = "Access denied",
                        content = @Content(mediaType = "text/plain")
                )
            }
    )
    @Counted(value = "tags_of_file_shared_updated_total", description = "How many times did the Tags of a file get updated")
    @Timed(value = "tags_of_file_shared_updated_time", description = "Time taken to update the tags of a file")
    public Response updateTagsSharedFiles(@Parameter(description = "The tags to set for the file") 
                                                @RequestBody List<@Valid TagInputDTO> tagDTOs,
                                          @Parameter(description = "the filepath inside the shared folder")
                                                @QueryParam("p") String subPath, 
                                          @Parameter(description = "the file to be edited")
                                                @PathParam("filename") String filename) {
                                                        
        if (filename == null || filename.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalide Id Daten").build();
        }
        //TODO Cleanup sub-path leading or closing '/'
        String filestoragePath = (subPath != null) ? "shared/" + subPath : "shared/";
        return updateTags(securityIdentity.getPrincipal().getName(), filestoragePath, filename, tagDTOs, "shared", subPath);

    }

    /**
     * This method defines the endpoint permitting the user to change the tags of a file in the folder filestorage/<user>/files/ . 
     * It is to note, that not yet existing tags may also be included in the tag list, as the application 
     * will create them accordingly.
     * 
     * @param tagDTOs List of tags to be linked with the file
     * @param subPath The relative directory path of the file
     * @param filename the filename including the filetype extension
     * @return a JSON representation of the new FileData defined by {@Link EditFileDataResponseDTO.java}
     */
    @PUT
    @Path("files/{filename}")
    @RolesAllowed({"user"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Retry(maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
            summary = "Updates the Tags of a File placed inside the files directory",
            description = "This Endpoint updates the Tag list associated with a file based on the Tag List send in the request body."
    )
    @APIResponses(
            value = {
                @APIResponse(
                        responseCode = "200",
                        description = "Successfully updated tags",
                        content = @Content(mediaType = "application/json", schema = @Schema(implementation = EditFileDataResponseDTO.class))
                ),
                @APIResponse(
                        responseCode = "400",
                        description = "Invalid Id or Tag list",
                        content = @Content(mediaType = "text/plain")
                ),
                @APIResponse(
                        responseCode = "404",
                        description = "No file could get identified by the data send Path and Query params",
                        content = @Content(mediaType = "text/plain")
                ),
                @APIResponse(
                        responseCode = "403",
                        description = "Access denied",
                        content = @Content(mediaType = "text/plain")
                )
            }
    )
    @Counted(value = "tags_of_file_files_updated_total", description = "How many times did the Tags of a file get updated")
    @Timed(value = "tags_of_file_files_updated_time", description = "Time taken to update the tags of a file")
    public Response updateTagsUserFiles(@Parameter(description = "The tags to set for the file") 
                                                @RequestBody List<@Valid TagInputDTO> tagDTOs,
                                        @Parameter(description = "the filepath inside the users files folder")
                                                @QueryParam("p") String subPath,
                                        @Parameter(description = "the file to be edited")
                                                @PathParam("filename") String filename) {
        if (filename == null || filename.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalide Id Daten").build();
        }
        //TODO Cleanup sub-path leading or closing '/' 
        String username = securityIdentity.getPrincipal().getName();
        String filestoragePath = (subPath != null) ? username + "/files/" + subPath : username + "/files/";
        return updateTags(username, filestoragePath, filename, tagDTOs, "files", subPath );
    }

    /**
     * This method defines the endpoint permitting the user to change the tags of a file in the folder filestorage/<user>/gallery/ . 
     * It is to note, that not yet existing tags may also be included in the tag list, as the application 
     * will create them accordingly.
     * 
     * @param tagDTOs List of tags to be linked with the file
     * @param filename the filename including the filetype extension
     * @return a JSON representation of the new FileData defined by {@Link EditFileDataResponseDTO.java}
     */
    @PUT
    @Path("gallery/{filename}")
    @RolesAllowed({"user"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Retry(maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
            summary = "Updates the Tags of a File placed inside the gallery directory",
            description = "This Endpoint updates the Tag list associated with a file based on the Tag List send in the request body."
    )
    @APIResponses(
            value = {
                @APIResponse(
                        responseCode = "200",
                        description = "Successfully updated tags",
                        content = @Content(mediaType = "application/json", schema = @Schema(implementation = EditFileDataResponseDTO.class))
                ),
                @APIResponse(
                        responseCode = "400",
                        description = "Invalid Id or Tag list",
                        content = @Content(mediaType = "text/plain")
                ),
                @APIResponse(
                        responseCode = "404",
                        description = "No file could get identified by the data send Path and Query params",
                        content = @Content(mediaType = "text/plain")
                ),
                @APIResponse(
                        responseCode = "403",
                        description = "Access denied",
                        content = @Content(mediaType = "text/plain")
                )
            }
    )
    @Counted(value = "tags_of_file_gallery_updated_total", description = "How many times did the Tags of a file get updated")
    @Timed(value = "tags_of_file_gallery_updated_time", description = "Time taken to update the tags of a file")
    public Response updateTagsUserGallery(@Parameter(description = "The tags to set for the file") 
                                                @RequestBody List<@Valid TagInputDTO> tagDTOs,
                                          @Parameter(description = "the file to be edited")
                                                @PathParam("filename") String filename) {
        if (filename == null || filename.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalide Id Daten").build();
        }
                                                    
        String username = securityIdentity.getPrincipal().getName();
        String filestoragePath = username + "/gallery/";
        return updateTags(username, filestoragePath, filename, tagDTOs, "gallery", "");
    }

    /**
     * This method  defines the endpoint used to delete Files placed inside the folder filestorage/<user>/files/.
     * @param filename the filename including the filetype extension
     * @param subPath The relative directory path of the file
     * @return a {@Link Response} defining the success of the request
     */
    @DELETE
    @Path("files/{filename}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Timeout(500)
    @Fallback(fallbackMethod = "deleteFallback")
    @Operation(
            summary = "deletes a file from the users files directory",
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
    @Counted(value = "delete_files_total", description = "How many times did a file get deleted from files")
    @Timed(value = "delete_files_time", description = "Time taken to delete a file from files")
    public Response deleteUserFile(@PathParam("filename") String filename,
            @QueryParam("p") String subPath) {

        if (filename == null || filename.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalide Id Daten").build();
        }
        //Cleanup sub-path leading or closing '/' 
        if(subPath != null && !subPath.isBlank()){
                if(subPath.charAt(0) == '/'){
                        subPath = subPath.replaceFirst("/", "");
                if(subPath.charAt(subPath.length()-1) != '/')
                        subPath = subPath.concat("/");
                }
        }
        
        String username = securityIdentity.getPrincipal().getName();
        String filestoragePath = (subPath != null) ? username + "/files/" + subPath : username + "/files/";

        return deleteFileInternal(filestoragePath, filename, username);
    }

    /**
     * This method  defines the endpoint used to delete Files placed inside the folder filestorage/shared/.
     * @param filename the filename including the filetype extension
     * @param subPath The relative directory path of the file
     * @return a {@Link Response} defining the success of the request
     */
    @DELETE
    @Path("shared/{filename}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Timeout(500)
    @Fallback(fallbackMethod = "deleteFallback")
    @Operation(
            summary = "deletes a file from the shared files directory",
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
    @Counted(value = "delete_shared_total", description = "How many times did a file get deleted from shared")
    @Timed(value = "delete_shared_time", description = "Time taken to delete a file from shared")
    public Response deleteSharedFile(@PathParam("filename") String filename,
            @QueryParam("p") String subPath) {

        if (filename == null || filename.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalide Id Daten").build();
        }
        //Cleanup sub-path leading or closing '/'
        String filestoragePath = (subPath != null) ? "shared/" + subPath : "shared/";
        String username = securityIdentity.getPrincipal().getName();
        return deleteFileInternal(filestoragePath, filename, username);
    }

    /**
     * This method defines the endpoint used to delete Files placed inside the folder filestorage/<user>/gallery/.
     * @param filename the filename including the filetype extension
     * @return a {@Link Response} defining the success of the request
     */
    @DELETE
    @Path("gallery/{filename}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Timeout(500)
    @Fallback(fallbackMethod = "deleteFallback")
    @Operation(
            summary = "deletes a file from the users gallery directory",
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
    @Counted(value = "delete_gallery_total", description = "How many times did a file get deleted from gallery")
    @Timed(value = "delete_gallery_time", description = "Time taken to delete a file from gallery")
    public Response deleteGalleryFile(@PathParam("filename") String filename) {
        if (filename == null || filename.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalide Id Daten").build();
        }
                                                    
        String username = securityIdentity.getPrincipal().getName();
        String filestoragePath = username + "/gallery/";
        return deleteFileInternal(filestoragePath, filename, username);
    }


    /**
     * This method defines the fallback logic if the DELETE Request for a File in either the
     * filestorage/<user>/files/ or filestorage/shared/ directory is failing to execute.
     * 
     * @param filename the filename including the filetype extension
     * @param subPath The relative directory path of the file
     * @return A {@Link Response} with the status service unavailable
     */
    @Consumes(MediaType.APPLICATION_JSON)
    public Response deleteFallback(@PathParam("filename") String filename,
            @QueryParam("p") String subPath) {
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                        .entity("Service Unavailable, please try again later.")
                        .build();
    }

    /**
     * This method defines the fallback logic if the DELETE Request for a File in the
     * filestorage/<user>/gallery/ directory is failing to execute.
     * 
     * @param filename the filename including the filetype extension
     * @return A {@Link Response} with the status service unavailable
     */
    @Consumes(MediaType.APPLICATION_JSON)
    public Response deleteFallback(@PathParam("filename") String filename) {
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                        .entity("Service Unavailable, please try again later.")
                        .build();
    }

    /**
     * This method is used to change the tag list associated with a file.
     * 
     * @param username Username of the User executing the request
     * @param filestoragePath the relative path of the file inside the filestorage folder
     * @param filename the filename including the filetype extension
     * @param tagDTOs the full list of tags to associate with the file
     * @param baseFolder the base folder of the file; either shared, files or gallery
     * @param relativePath the relative path of the file inside the base folder
     * @return A {@Link Response} defining the result of the request
     */
    private Response updateTags(String username, 
                                String filestoragePath, 
                                String filename, 
                                List<TagInputDTO> tagDTOs, 
                                String baseFolder, 
                                String relativePath) {
        if(username == null || username.isBlank())
                return Response.status(Response.Status.FORBIDDEN)
                        .entity("User not found").build();
        
        if (tagDTOs == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Fehlende Tag Daten").build();
        }

        List<TagEntity> dataToPersist = tagDTOs.stream().map(TagInputDTO::toEntity).toList();

        FileDataEntity entity = this.editFileService.editTags(filename, filestoragePath, dataToPersist);

        if (entity != null) {
            List<LinkDTO> links = LinkGeneratorService.generateLinksForFile(uriInfo, filename, relativePath, baseFolder);
            return Response.ok().entity(EditFileDataResponseDTO.toDTO(entity, links)).build();
        }

        return Response.status(Response.Status.NOT_FOUND).entity("Die Datei existiert nicht").build();
    }

    private Response deleteFileInternal(String filepath,  String filename, String username){
        if (filename == null || filepath == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalide Id Daten").build();
        }

        SecurityData securityData = new SecurityData(filename,
                filepath, username);

        if (!accessChecker.hasAccess(securityData)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .build();
        }

        
        boolean deleted = this.editFileService.deleteFile(filename, filepath);
        if (deleted) {    
            return Response.status(Response.Status.NO_CONTENT).build();
        }
        else{
            try {
                tm.setRollbackOnly(); //rollback DB delete if File was not deleted
            } catch (SystemException | IllegalStateException e) {
                return Response.status(404).entity("File not found").build();
            }
        }

        return Response.status(404).entity("File not found").build();
    }
}
