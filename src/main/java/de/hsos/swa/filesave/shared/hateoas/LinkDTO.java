package de.hsos.swa.filesave.shared.hateoas;

import java.util.List;

import de.hsos.swa.filesave.bearbeiten.boundary.rs.api.EditFileResource;
import de.hsos.swa.filesave.download.boundary.rest.DonwloadFileResource;
import jakarta.ws.rs.core.UriInfo;

public record LinkDTO(String rel, String href, String method) {

    public static List<LinkDTO> fileLinks(UriInfo uriInfo, String filename, String filepath){
        return List.of(
                new LinkDTO(
                    "download", 
                    uriInfo.getBaseUriBuilder().path(DonwloadFileResource.class).path("file").build().toString(),  //TODO: edit link
                    "GET"),
                new LinkDTO(
                    "edit_tags", 
                    uriInfo.getBaseUriBuilder().path(EditFileResource.class).build().toString(), 
                    "PUT"), 
                new LinkDTO(
                    "delete", 
                    uriInfo.getBaseUriBuilder()
                            .path(EditFileResource.class)
                            .queryParam("filename", filename)
                            .queryParam("filepath", filepath)
                            .build().toString(), 
                    "DELETE") 
            );

    }

    public static List<LinkDTO> imageLinks(UriInfo uriInfo, String filename, String filepath){
        return List.of(
                new LinkDTO(
                    "download", 
                    uriInfo.getBaseUriBuilder().path(DonwloadFileResource.class).path("image").build().toString(),  //TODO: edit link
                    "GET"),
                new LinkDTO(
                    "edit_tags", 
                    uriInfo.getBaseUriBuilder().path(EditFileResource.class).build().toString(), 
                    "PUT"), 
                new LinkDTO(
                    "delete", 
                    uriInfo.getBaseUriBuilder()
                            .path(EditFileResource.class)
                            .queryParam("filename", filename)
                            .queryParam("filepath", filepath)
                            .build().toString(), 
                    "DELETE") 
            );

    }
}
