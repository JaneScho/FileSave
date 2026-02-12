package de.hsos.swa.filesave.download.boundary.rest;

import java.io.File;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

import de.hsos.swa.filesave.download.entity.FileStorageDownload;
import de.hsos.swa.filesave.shared.securityAdapter.AccessChecker;
import de.hsos.swa.filesave.shared.securityAdapter.SecurityData;
import io.quarkus.logging.Log;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * @author Jannes Schophuis
 */
@RequestScoped
@Path("api/download")
@Transactional
public class DonwloadFileResource {

    @Inject
    private SecurityIdentity securityIdentity;
    @Inject
    private AccessChecker accessChecker;
    @Inject
    private FileStorageDownload fileStorage;

    /**
     * Sends a response with the requested file as a download (in a browser it
     * automatically downloads in the correct file format. Insomnia creates a
     * .bin as the default)
     *
     * @param folderPath refers to the paths inside the user dir
     * @return The requested File as a Multipart Form
     */
    @GET
    @Path("file/{filename}")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    @Retry(maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
            summary = "Downloads the Requested file from filestorage/<user>/files",
            description = "This Endpoint Downloads the Requested file from filestorage/<user>/files a file"
                    + "based on the provided filename and possible sub path."
    )
    @APIResponses(
            value = {
                @APIResponse(
                        responseCode = "200",
                        description = "Successfully downloaded the file",
                        content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM)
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
    public Response getFile(@Parameter(description = "Sub folder path in filestorage/<user>/files") @QueryParam("p") String folderPath, 
                            @Parameter(description = "Filename + extension of the file to be retrieved") @PathParam("filename") String filename) {
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.UNAUTHORIZED).build();

        //add leading and closing '/' to user defined path
        if (folderPath == null || folderPath.isBlank()) {
            folderPath = "/";
        } else if (folderPath.charAt(0) != '/') {
            folderPath = "/" + folderPath;
        } 
        if(folderPath.lastIndexOf('/') != folderPath.length()-1)
            folderPath = folderPath.concat("/");

        String path = username + "/files" + folderPath;
        return getUserFileInternal(username, path, filename);
    }

    @GET
    @Path("shared/{filename}")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    @Retry(maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
            summary = "Downloads the Requested file from filestorage/shared",
            description = "This Endpoint Downloads the Requested file from filestorage/shared a file"
                    + "based on the provided filename and possible sub path."
    )
    @APIResponses(
            value = {
                @APIResponse(
                        responseCode = "200",
                        description = "Successfully downloaded the file",
                        content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM)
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
    public Response getSharedFile(@Parameter(description = "Sub folder path in filestorage/shared") @QueryParam("p") String folderPath, 
                                  @Parameter(description = "Filename + extension of the file to be retrieved")  @PathParam("filename") String filename) {
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();

        return getSharedFileInternal(folderPath, filename);
    }

    /**
     * Sends a response with the requested image file
     *
     * @param imagename the name and fileextension of the file
     * @return The requested File as a Multipart Form
     */
    @GET
    @Path("gallery/{imagename}")
    @RolesAllowed({"user"})
    @Produces({"image/jpeg", "image/png"})
    @Retry(maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
            summary = "Downloads the Requested file from filestorage/<user>/gallery",
            description = "This Endpoint Downloads the Requested file from filestorage/<user>/gallery as a imagefile"
                    + "based on the provided filename."
    )
    @APIResponses(
            value = {
                @APIResponse(
                        responseCode = "200",
                        description = "Successfully downloaded the file",
                        content = @Content(mediaType = "image/jpeg image/png")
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
    public Response getImage(@Parameter(description = "Filename + extension of the file to be retrieved") @PathParam("imagename") String imagename) {
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();
        return getImageInternal(username, imagename);
    }



    public Response getImageInternal(String username, String imagename) {
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();
        if (imagename.isBlank()) {
            return Response.status(Status.BAD_REQUEST).build();
        }

        fileStorage.createRootDir(username); //does nothing if present already
        
        SecurityData securityData = new SecurityData(imagename, username + "/gallery/", username);
        if (!accessChecker.hasAccess(securityData)) {
            Log.error("Forbidden access on: " + securityData.filepath());
            return Response.status(403).entity("Zugriff nicht erlaubt").build();
        }

        File requestedFile = fileStorage.getFile(username + "/gallery/", imagename);
        if (requestedFile == null) {
            return Response.status(Status.NOT_FOUND).build();
        }

        return Response.ok(requestedFile).type(getImageMediaType(imagename)).build();
    }

    public Response getUserFileInternal(String username, String folderPath, String filename) {
        if (filename.isBlank()) {
            return Response.status(Status.BAD_REQUEST).build();
        }

        fileStorage.createRootDir(username); //does nothing if present already

        Response response = buildGetFileResponse(folderPath, filename);

        //checking if user has access to file
        SecurityData securityData = new SecurityData(filename, folderPath, username);
        if (!accessChecker.hasAccess(securityData)) {
            Log.info("ACCESS DENIED AT GATEWAY FOR: " + folderPath);
            return Response.status(403).entity("Zugriff nicht erlaubt").build();
        }
        return response;
    }


    public Response getSharedFileInternal(String folderPath, String filename) {
        if (filename.isBlank()) {
            return Response.status(Status.BAD_REQUEST).build();
        }

        //add leading '/' to user defined path 
        if (folderPath == null || folderPath.isBlank()) {
            folderPath = "/";
        } else if (folderPath.charAt(0) != '/') {
            folderPath = "/" + folderPath;
        }
        if(folderPath.lastIndexOf('/') != folderPath.length()-1)
            folderPath = folderPath.concat("/");

        String path = "shared/" + folderPath;
        return buildGetFileResponse(path, filename);
    }


    /**
     * @param filestoragePath is the path from the application root folder
     */
    private Response buildGetFileResponse(String filestoragePath, String filename) {
        Log.info("starting download file get: " + filestoragePath);
        File requestedFile = fileStorage.getFile(filestoragePath, filename);
        if (requestedFile == null || !requestedFile.exists()) {
            return Response.status(Status.NOT_FOUND).build();
        }

        return Response.ok(requestedFile)
                .header("Content-Disposition",
                        "attachment; filename=\"" + filename + "\"")
                .build();
    }



    private String getImageMediaType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }

}
