package de.hsos.swa.filesave.download.boundary.web;

import java.util.ArrayList;
import java.util.List;

import de.hsos.swa.filesave.download.boundary.dto.FileRequestDTO;
import de.hsos.swa.filesave.download.boundary.rest.DonwloadFileResource;
import de.hsos.swa.filesave.download.boundary.web.dto.FileOverviewDTO;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RequestScoped
@Path("/files")
public class FilesWebResource {

    @Inject
    Template filesHtml;

    @Inject
    private DonwloadFileResource fileResource;

    @GET
    public TemplateInstance getFiles() {
        List<FileOverviewDTO> fileList = new ArrayList<>();
        fileList.add(new FileOverviewDTO("datei.txt", false));
        fileList.add(new FileOverviewDTO("folder", true));
        fileList.add(new FileOverviewDTO("datei2.txt", false));
        return filesHtml.data("nutzername", "TestUser1")
                        .data("files", fileList)
                        .data("path","/");
    }

    @POST
    @Path("download")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response downloadFileFromWeb(@FormParam("filePath") String filepath,
                                        @FormParam("fileName") String fileName){
        FileRequestDTO requestDTO = new FileRequestDTO(filepath, fileName);
        return fileResource.getFile(requestDTO);
    }
}
