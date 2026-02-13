package de.hsos.swa.filesave.shared.hateoas;

import java.util.List;

import de.hsos.swa.filesave.bearbeiten.boundary.rs.api.EditFileResource;
import de.hsos.swa.filesave.download.boundary.rest.DonwloadFileResource;
import de.hsos.swa.filesave.download.boundary.rest.DownloadFilesResource;
import de.hsos.swa.filesave.upload.boundary.rs.FileUploadResource;
import jakarta.ws.rs.core.UriInfo;

/**
 * @author Chantal Westenberg
 */
public class LinkGeneratorService {

    public static List<LinkDTO> generateLinksForFile(UriInfo uriInfo, String filename, String filepath, String type){
        if(filepath == null){
            filepath = "";
        }
       if(type.equals("gallery")){
        return List.of(
            new LinkDTO("upload",
                            uriInfo.getBaseUriBuilder()
                            .path(FileUploadResource.class)
                            .path(type)
                            .build()
                            .toString(),
                            "POST"),
            new LinkDTO("edit tags",
                            uriInfo.getBaseUriBuilder()
                            .path(EditFileResource.class)
                            .path(type)
                            .path(filename)
                            .build()
                            .toString(),
                            "PUT"),
            new LinkDTO("delete file",
                            uriInfo.getBaseUriBuilder()
                            .path(EditFileResource.class)
                            .path(type)
                            .path(filename)
                            .build()
                            .toString(),
                            "DELETE"),
            new LinkDTO("get all gallery",
                            uriInfo.getBaseUriBuilder()
                            .path(DownloadFilesResource.class)
                            .path(type)
                            .build()
                            .toString(),
                            "GET"),
            new LinkDTO("download",
                            uriInfo.getBaseUriBuilder()
                            .path(DonwloadFileResource.class)
                            .path(type)
                            .path(filename)
                            .build()
                            .toString(),
                            "GET")     
            );

       } else if(type.equals("shared")|| type.equals("files")){
            return List.of(
            new LinkDTO("upload",
                            uriInfo.getBaseUriBuilder()
                            .path(FileUploadResource.class)
                            .path(type)
                            .build()
                            .toString(),
                            "POST"),
            new LinkDTO("edit tags",
                            uriInfo.getBaseUriBuilder()
                            .path(EditFileResource.class)
                            .path(type)
                            .path(filename)
                            .queryParam("p", filepath)
                            .build()
                            .toString(),
                            "PUT"),
            new LinkDTO("delete file",
                            uriInfo.getBaseUriBuilder()
                            .path(EditFileResource.class)
                            .path(type)
                            .path(filename)
                            .queryParam("p", filepath)
                            .build()
                            .toString(),
                            "DELETE"),
            new LinkDTO("get all gallery",
                            uriInfo.getBaseUriBuilder()
                            .path(DownloadFilesResource.class)
                            .path(type)
                            .build()
                            .toString(),
                            "GET"),
            new LinkDTO("download",
                            uriInfo.getBaseUriBuilder()
                            .path(DonwloadFileResource.class)
                            .path(type)
                            .path(filename)
                            .queryParam("p", filepath)
                            .build()
                            .toString(),
                            "GET")     
            );
       } 
       return List.of();
    }
}
