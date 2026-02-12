package de.hsos.swa.filesave.download.boundary.web;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

import de.hsos.swa.filesave.download.boundary.dto.FileListDTO;
import de.hsos.swa.filesave.download.boundary.rest.DownloadFilesResource;
import de.hsos.swa.filesave.download.boundary.web.dto.FileOverviewDTO;
import de.hsos.swa.filesave.download.entity.FileStorageDownload;
import io.quarkus.logging.Log;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

/**
 * @author Jannes Schophuis
 */
@RequestScoped
@Path("/search")
public class SearchWebResource {

    @Inject
    Template searchHtml;

    @Inject
    Template errorHtml;

    @Inject
    private DownloadFilesResource fileResource;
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
            description = "Gets the Webpage for the search Interface"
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
    public TemplateInstance getSearch(@QueryParam("s") List<String> tags) {
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) {
            return errorHtml.data("error", "403 Zugriff nicht erlaubt. Login nicht valide oder ausgelaufen");
        }

        List<FileOverviewDTO> fileList = new ArrayList<>();
        if (tags != null && !tags.isEmpty()) {
            List<FileListDTO> filesDTO = fileResource.getFilesByTagInternal(tags, username);
            fileList = new ArrayList<>(filesDTO.stream().map(FileOverviewDTO::toDto).toList());
        }
        Log.info(fileList);
        return searchHtml.data("username", username)
                .data("files", fileList);
    }
}
