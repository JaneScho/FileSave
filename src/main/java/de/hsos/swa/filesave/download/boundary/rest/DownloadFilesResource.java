package de.hsos.swa.filesave.download.boundary.rest;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

import de.hsos.swa.filesave.download.boundary.dto.FileListDTO;
import de.hsos.swa.filesave.download.entity.FileListEntity;
import de.hsos.swa.filesave.download.entity.FileStorageDownload;
import io.quarkus.logging.Log;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * @author Jannes Schophuis
 */
@Path("api/download/list")
@Transactional
public class DownloadFilesResource {

    @Inject
    private SecurityIdentity securityIdentity;

    @Inject
    private FileStorageDownload fileStorage;

    /**
     * Creates a JSON-Resopnse that represents the Contents of the 
     * requestet folder
     * @param subPath the folder that is supposed to be listed relative to the users root dir
     * @return A JSON containing information what files and folders exist in the folder of the user files dir
     */
    @GET
    @Path("files")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    @Retry(maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
            summary = "Lists the files stored in filestorage/<user>/files",
            description = "This Endpoint Lists the files stored in filestorage/<user>/files as a json"
                    + "based on the provided filename and possible sub path."
    )
    @APIResponses(
            value = {
                @APIResponse(
                        responseCode = "200",
                        description = "Successfully retrieved the files in requested folder",
                        content = @Content(mediaType = MediaType.APPLICATION_JSON)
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
    public Response getFileList(@Parameter(description = "Sub folder path in filestorage/<user>/files") @QueryParam("p") String subPath){
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();

        fileStorage.createRootDir(username); //does nothing if present already
        //access only to own files, path created with username derived from login
        String filestoragePath = (subPath != null) ? username + "/files/" + subPath : username + "/files/";

        List<FileListEntity> fileList = fileStorage.listFolderFiles(filestoragePath);
        if(fileList == null)
            return Response.status(404).build();
        List<FileListDTO> dtoList = fileList.stream().map(FileListDTO::toDTO).toList();
        
        return Response.ok(dtoList).build();
    }

    /**
     * Creates a JSON-Resopnse that represents the Contents of the 
     * requestet folder
     * @param subPath the folder that is supposed to be listed relative to the shared root dir
     * @return A JSON containing information what files and folders exist in the folder of shared
     */
    @GET
    @Path("shared")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    @Retry(maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
            summary = "Lists the files stored in filestorage/shared",
            description = "This Endpoint Lists the files stored in filestorage/shared as a json"
                    + "based on the provided filename and possible sub path."
    )
    @APIResponses(
            value = {
                @APIResponse(
                        responseCode = "200",
                        description = "Successfully retrieved the files in requested folder",
                        content = @Content(mediaType = MediaType.APPLICATION_JSON)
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
    public Response getSharedFileList(@Parameter(description = "Sub folder path in filestorage/shared") @QueryParam("p") String subPath){
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();

        fileStorage.createRootDir(username); //does nothing if present already
        String filestoragePath = (subPath != null) ? "shared/" + subPath : "shared/";

        List<FileListEntity> fileList = fileStorage.listFolderFiles(filestoragePath);
        if(fileList == null)
            return Response.status(404).build();
        List<FileListDTO> dtoList = fileList.stream().map(FileListDTO::toDTO).toList();
        
        return Response.ok(dtoList).build();
    }

    /**
     * Creates a JSON-Resopnse that represents the Contents of the 
     * requestet folder
     * @return A JSON containing information what files and folders exist in the folder of shared
     */
    @GET
    @Path("gallery")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    @Retry(maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
            summary = "Lists the files stored in filestorage/<user>/gallery",
            description = "This Endpoint Lists the files stored in filestorage/<user>/gallery as a json"
                    + "based on the provided filename."
    )
    @APIResponses(
            value = {
                @APIResponse(
                        responseCode = "200",
                        description = "Successfully retrieved the files in requested folder",
                        content = @Content(mediaType = MediaType.APPLICATION_JSON)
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
    public Response getGalleryFileList(){
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();
        fileStorage.createRootDir(username); //does nothing if present already

        String filestoragePath = username + "/gallery/";
        //access only to own files, path created with username derived from login
        List<FileListEntity> fileList = fileStorage.listFolderFiles(filestoragePath);
        if(fileList == null)
            return Response.status(404).entity("Could not find requested files").build();
        List<FileListDTO> dtoList = fileList.stream().map(FileListDTO::toDTO).toList();
        
        return Response.ok(dtoList).build();
    }

    @GET
    @Path("tags")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    @Retry(maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
            description = "Creates a list of all files the user has access to and are marked with requested Tag."
    )
    @APIResponses(
            value = {
                @APIResponse(
                        responseCode = "200",
                        description = "Successfully retrieved the files with the requested Tag",
                        content = @Content(mediaType = MediaType.APPLICATION_JSON)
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
    public Response getFilesByTag(@Parameter(description = "List of tags to search for") @QueryParam("tags") List<String> tags){
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();

        List<FileListDTO> dtoList = getFilesByTagInternal(tags,username);
        return Response.ok(dtoList).build();
    }


    public List<FileListDTO> getFilesByTagInternal(List<String> tags, String username){
        List<FileListEntity> files = new ArrayList<>();
        for(String tag: tags){
            Log.info("Searching for tag: " + tag);
            List<FileListEntity> entities = fileStorage.listFilesByTag(tag, username);
            for(FileListEntity entity: entities){
                //add if not already existent in files
                boolean alreadyExists = false;
                for(FileListEntity exitisting: files){
                    if (entity.equals(exitisting))
                        alreadyExists = true;
                }
                if(!alreadyExists)
                    files.add(entity);
            }
        }
        return files.stream().map(FileListDTO::toDTO).toList();
    }
}
