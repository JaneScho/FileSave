package de.hsos.swa.filesave.download.boundary.web;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

import de.hsos.swa.filesave.download.boundary.rest.DonwloadFileResource;
import de.hsos.swa.filesave.download.boundary.web.dto.FileOverviewDTO;
import de.hsos.swa.filesave.download.entity.FileListEntity;
import de.hsos.swa.filesave.download.entity.FileStorageDownload;
import io.quarkus.logging.Log;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * @author Jannes Schophuis
 */
@RequestScoped
@Path("/gallery")
public class GalleryWebResource {

    @Inject
    Template galleryHtml;

    @Inject
    Template errorHtml;

    @Inject
    private DonwloadFileResource fileResource;
    @Inject
    private FileStorageDownload fileStorage;
    @Inject
    private SecurityIdentity securityIdentity;


    @GET
    @RolesAllowed({"user"})
    @Produces(MediaType.TEXT_HTML)
    @Retry(maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
            description = "Gets the Webpage for the gallery Interface"
    )
    @APIResponses(
            value = {
                @APIResponse(
                        responseCode = "200",
                        description = "Successfully retrieved the page",
                        content = @Content(mediaType = MediaType.TEXT_HTML)
                ),
                @APIResponse(
                        responseCode = "403",
                        description = "Access denied",
                        content = @Content(mediaType = "text/plain")
                )
            }
    )
    public TemplateInstance getFiles() {
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) {
            return errorHtml.data("error", "403 Zugriff nicht erlaubt. Login nicht valide oder ausgelaufen");
        }

        //path defined by username, access only to own files
        String path = (username + "/gallery/").replace("\\", "/");
        
        //check if user files root dir exists, if not create
        fileStorage.createRootDir(username);

        List<FileListEntity> fileEntityList = fileStorage.listFolderFiles("", username + "/gallery/");
        if (fileEntityList == null) {
            return errorHtml.data("error", "404 - Konnte angefragten Ordner nicht finden");
        }
        //need to create a new arrayList because of unsupported operation when just toList() called
        List<FileOverviewDTO> fileList = new ArrayList(fileEntityList.stream().map(FileOverviewDTO::toDto).toList());

        return galleryHtml.data("username", username)
                .data("files", fileList)
                .data("path", path);
    }

    @POST
    @Path("download")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    @Retry(maxRetries = 3, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Operation(
            summary = "Downloads the Requested file from filestorage/<user>/gallery",
            description = "This Endpoint Downloads the Requested file from filestorage/<user>/gallery .As a file"
                    + "based on the provided filename."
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
    public Response downloadFileFromWeb(@FormParam("filePath") String filepath,
            @FormParam("fileName") String fileName) {
        Log.info("attempting download: " + filepath + fileName);
        //security
        String username = securityIdentity.getPrincipal().getName();
        //SecurityData securityData = new SecurityData(fileName, filepath, username);
        Log.warn("checking:" + filepath);
        Log.warn(filepath+fileName);
        /* if (!accessChecker.hasAccess(securityData)) {
            Log.error("403");
            return Response.status(Status.FORBIDDEN).entity("Zugriff nicht erlaubt").build();
        } */
        //username is already in filepath
        return fileResource.getUserFileInternal(username, filepath, fileName);
    }
}
