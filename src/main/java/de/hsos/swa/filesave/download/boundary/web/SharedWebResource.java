package de.hsos.swa.filesave.download.boundary.web;

import java.nio.file.Paths;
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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * @author Jannes Schophuis
 */
@RequestScoped
@Path("/shared")
public class SharedWebResource {

    @Inject
    Template sharedHtml;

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
            description = "Gets the Webpage for the shared files Interface"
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
    public TemplateInstance getFiles(@QueryParam("p") String pathQuery) {
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) {
            return errorHtml.data("error", "403 Zugriff nicht erlaubt. Login nicht valide oder ausgelaufen");
        }

        //cleaning up query param
        pathQuery = cleanQueryPath(pathQuery);
        if (pathQuery.contains("/../") || pathQuery.contains("../")
                || pathQuery.contains("/..") || pathQuery.equals("..")) {
            return errorHtml.data("error", "Angefragter Pfad ist nicht erlaubt");
        }
        //path defined by username, access only to own files
        String path = ("shared/" + pathQuery).replace("\\", "/");
        
        //check if user files root dir exists, if not create
        fileStorage.createRootDir(username);

        List<FileListEntity> fileEntityList = fileStorage.listFolderFiles(pathQuery, "shared/");
        if (fileEntityList == null) {
            return errorHtml.data("error", "404 - Konnte angefragten Ordner nicht finden");
        }
        //need to create a new arrayList because of unsupported operation when just toList() called
        List<FileOverviewDTO> fileList = new ArrayList(fileEntityList.stream().map(FileOverviewDTO::toDto).toList());

        if (!pathQuery.isBlank()) {
            String upPath = getUpFolderPath(path, "shared");
            Log.info("Up path: " + upPath);
            fileList.add(0, new FileOverviewDTO("..", upPath, true, new ArrayList<>()));
        }

        return sharedHtml.data("username", username)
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
            summary = "Downloads the Requested file from filestorage/shared",
            description = "This Endpoint Downloads the Requested file from filestorage/shared .As a file"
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
    public Response downloadFileFromWeb(@FormParam("filePath") String filepath,
            @FormParam("fileName") String fileName) {
        Log.info("attempting download: " + filepath + fileName);
        //security
        String username = securityIdentity.getPrincipal().getName();
        
        //username is already in filepath
        return fileResource.getUserFileInternal(username, filepath, fileName);
    }
    

    private String getUpFolderPath(String fullPath, String rootFolder) {
        fullPath = fullPath.replace(rootFolder, ""); //cut root folder from path
        if(fullPath.charAt(fullPath.length()-1) == '/')
            fullPath = fullPath.substring(0,fullPath.lastIndexOf('/')); //cut off closing /
        int seperator = fullPath.lastIndexOf('/');
        if (seperator == -1) {
            return fullPath;
        }

        return fullPath.substring(0, seperator);
    }
    
    private String cleanQueryPath(String pathQuery) {
        if (pathQuery != null && !pathQuery.isBlank()) {
            pathQuery = pathQuery.replace("\\", "/");

            if (pathQuery.charAt(0) == '/')
                pathQuery = pathQuery.replaceFirst("/", "");

            pathQuery = Paths.get(pathQuery).normalize().toString();
            if (pathQuery.charAt(pathQuery.length() - 1) != '/')
                pathQuery = pathQuery.concat("/");
        } else if (pathQuery == null) {
            pathQuery = "";
        }
        return pathQuery;
    }
}
