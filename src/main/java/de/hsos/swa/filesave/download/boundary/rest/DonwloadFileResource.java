package de.hsos.swa.filesave.download.boundary.rest;

import java.io.File;

import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;

import de.hsos.swa.filesave.download.boundary.dto.FileRequestDTO;
import de.hsos.swa.filesave.download.entity.FileStorageDownload;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@RequestScoped
@Path("api/download")
@Transactional
public class DonwloadFileResource {
    
    @Inject
    private FileStorageDownload fileStorage;

    /**
     * Sends a response with the requested file as a download (in a browser it automatically downloads 
     * in the correct file format. Insomnia creates a .bin as the default)
     * @param request a {@link FileResquestDTO} that contains the path and name of the file
     * @return The requested File as a Multipart Form
     */
    @GET
    @Path("file")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response getFile(@RequestBody FileRequestDTO request){
        //TODO add user recognition to define root folder
        if(request == null || request.fileName().isBlank())
            return Response.status(Status.BAD_REQUEST).build();

        File requestedFile = fileStorage.getFile(request.path(), request.fileName());
        if(requestedFile == null)
            return Response.status(Status.NOT_FOUND).build();
            
        return Response.ok(requestedFile)
                .header("Content-Disposition",
                        "attachment; filename=\"" + request.fileName() + "\"")
                .build();
    }

    /**
     * Sends a response with the requested image file
     * @param request a {@link FileResquestDTO} that contains the path and name of the file
     * @return The requested File as a Multipart Form
     */
    @GET
    @Path("image")
    @Produces({"image/jpeg", "image/png"})
    public Response getImage(@RequestBody FileRequestDTO request){
        //TODO add user recognition to define root folder
        if(request == null || request.fileName().isBlank())
            return Response.status(Status.BAD_REQUEST).build();

        File requestedFile = fileStorage.getFile(request.path(), request.fileName());
        if(requestedFile == null)
            return Response.status(Status.NOT_FOUND).build();
            
        return Response.ok(requestedFile).build();
    }

    
}
