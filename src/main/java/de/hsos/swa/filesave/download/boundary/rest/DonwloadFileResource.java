package de.hsos.swa.filesave.download.boundary.rest;

import java.io.File;

import de.hsos.swa.filesave.download.entity.FileStorageDownload;
import de.hsos.swa.filesave.shared.securityAdapter.AccessChecker;
import de.hsos.swa.filesave.shared.securityAdapter.SecurityData;
import io.quarkus.logging.Log;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@RequestScoped
@Path("api/download")
@Transactional
public class DonwloadFileResource {

    @Inject
    private SecurityIdentity securityIdentity;
    @Inject
    private AccessChecker accessChecker;
    @Inject
    private FileStorageDownload fileStorage;

    /**
     * Sends a response with the requested file as a download (in a browser it
     * automatically downloads in the correct file format. Insomnia creates a
     * .bin as the default)
     *
     * @param folderPath refers to the paths inside the user dir
     * @return The requested File as a Multipart Form
     */
    @GET
    @Path("file/{filename}")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response getFile(@QueryParam("p") String folderPath, @PathParam("filename") String filename) {
        //TODO add user recognition to define root folder
        String username = securityIdentity.getPrincipal().getName();
        return getUserFileInternal(username, folderPath, filename);
    }

    @GET
    @Path("shared/{filename}")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response getSharedFile(@QueryParam("p") String folderPath, @PathParam("filename") String filename) {
        //TODO add user recognition to define if call is allowed

        return getSharedFileInternal(folderPath, filename);
    }

    /**
     * Sends a response with the requested image file
     *
     * @param imagename the name and fileextension of the file
     * @return The requested File as a Multipart Form
     */
    @GET
    @Path("gallery/{imagename}")
    @RolesAllowed({"user"})
    @Produces({"image/jpeg", "image/png"})
    public Response getImage(@PathParam("imagename") String imagename) {
        //TODO add user recognition to define root folder
        String username = securityIdentity.getPrincipal().getName();
        return getImageInternal(username, imagename);
    }

    public Response getImageInternal(String username, String imagename) {
        if (imagename.isBlank()) {
            return Response.status(Status.BAD_REQUEST).build();
        }

        fileStorage.createRootDir(username); //does nothing if present already
        
        SecurityData securityData = new SecurityData(imagename, username + "/gallery/", username);
        if (!accessChecker.hasAccess(securityData)) {
            Log.error("Forbidden access on: " + securityData.filepath());
            return Response.status(403).entity("Zugriff nicht erlaubt").build();
        }

        File requestedFile = fileStorage.getFile(username + "/gallery/", imagename);
        if (requestedFile == null) {
            return Response.status(Status.NOT_FOUND).build();
        }

        return Response.ok(requestedFile).type(getImageMediaType(imagename)).build();
    }

    public Response getUserFileInternal(String username, String folderPath, String filename) {
        if (filename.isBlank()) {
            return Response.status(Status.BAD_REQUEST).build();
        }

        fileStorage.createRootDir(username); //does nothing if present already

        //add leading '/' to user defined path
        if (folderPath == null || folderPath.isBlank()) {
            folderPath = "/";
        } else if (folderPath.charAt(0) != '/') {
            folderPath = "/" + folderPath;
        }

        String path = username + folderPath;
        SecurityData securityData = new SecurityData(filename, path, username);
        if (!accessChecker.hasAccess(securityData)) {
            return Response.status(403).entity("Zugriff nicht erlaubt").build();
        }
        return buildGetFileResponse(path, filename);
    }

    public Response getSharedFileInternal(String folderPath, String filename) {
        if (filename.isBlank()) {
            return Response.status(Status.BAD_REQUEST).build();
        }

        //add leading '/' to user defined path 
        if (folderPath == null || folderPath.isBlank()) {
            folderPath = "/";
        } else if (folderPath.charAt(0) != '/') {
            folderPath = "/" + folderPath;
        }

        String path = "shared/" + securityIdentity.getPrincipal().getName() + folderPath;
        return buildGetFileResponse(path, filename);
    }

    /**
     * @param filestoragePath is the path from the application root folder
     */
    private Response buildGetFileResponse(String filestoragePath, String filename) {
        Log.info("starting download file get: " + filestoragePath);
        File requestedFile = fileStorage.getFile(filestoragePath, filename);
        if (requestedFile == null) {
            return Response.status(Status.NOT_FOUND).build();
        }

        return Response.ok(requestedFile)
                .header("Content-Disposition",
                        "attachment; filename=\"" + filename + "\"")
                .build();
    }

    private String getImageMediaType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }

}
