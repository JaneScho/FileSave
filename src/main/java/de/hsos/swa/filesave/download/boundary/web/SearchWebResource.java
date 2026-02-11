package de.hsos.swa.filesave.download.boundary.web;

import java.util.ArrayList;
import java.util.List;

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
import jakarta.ws.rs.QueryParam;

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
