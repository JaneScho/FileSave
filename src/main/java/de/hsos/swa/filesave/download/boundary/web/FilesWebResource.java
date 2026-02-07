package de.hsos.swa.filesave.download.boundary.web;

import java.nio.file.Paths;
import java.util.List;

import de.hsos.swa.filesave.download.boundary.rest.DonwloadFileResource;
import de.hsos.swa.filesave.download.boundary.web.dto.FileOverviewDTO;
import de.hsos.swa.filesave.download.entity.FileListEntity;
import de.hsos.swa.filesave.download.entity.FileStorageDownload;
import io.quarkus.logging.Log;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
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

@RequestScoped
@Path("/files")
public class FilesWebResource {

    @Inject
    Template filesHtml;

    @Inject
    Template error404Html;

    @Inject
    private DonwloadFileResource fileResource;
    @Inject
    private FileStorageDownload fileStorage;

    @GET
    public TemplateInstance getFiles(@QueryParam("p") String pathQuery) {
        String username = "TestUser";
        String path = "/files/";
        if(pathQuery != null && !pathQuery.isBlank()){
            if(pathQuery.charAt(0) == '/')
                pathQuery = pathQuery.replaceFirst("/", "");
            pathQuery = Paths.get(pathQuery).normalize().toString();
            path = path + pathQuery;
        }
        List<FileListEntity> fileEntityList = fileStorage.listFolderFiles(username + path);
        if(fileEntityList == null)
            return error404Html.instance();
        List<FileOverviewDTO> fileList = fileEntityList.stream().map(FileOverviewDTO::toDto).toList();

        return filesHtml.data("username", username)
                        .data("files", fileList)
                        .data("path",path);
    }

    @POST
    @Path("download")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response downloadFileFromWeb(@FormParam("filePath") String filepath,
                                        @FormParam("fileName") String fileName){
        String username = "TestUser";
        Log.info("attempting download: " + filepath + fileName);
        return fileResource.getUserFileInternal(username, filepath, fileName);
    }
}
