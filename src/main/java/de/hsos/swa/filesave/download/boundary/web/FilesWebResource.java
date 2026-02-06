package de.hsos.swa.filesave.download.boundary.web;

import java.util.ArrayList;
import java.util.List;

import de.hsos.swa.filesave.download.boundary.web.dto.FileOverviewDTO;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

@RequestScoped
@Path("/files")
public class FilesWebResource {

    @Inject
    Template filesHtml;

    @GET
    public TemplateInstance getFiles() {
        List<FileOverviewDTO> fileList = new ArrayList<>();
        fileList.add(new FileOverviewDTO("datei.txt", true));
        return filesHtml.data("nutzername", "TestUser1").data("files", fileList);
    }
}
