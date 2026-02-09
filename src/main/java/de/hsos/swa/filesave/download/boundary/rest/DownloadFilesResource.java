package de.hsos.swa.filesave.download.boundary.rest;

import java.util.ArrayList;
import java.util.List;

import de.hsos.swa.filesave.download.boundary.dto.FileListDTO;
import de.hsos.swa.filesave.download.entity.FileListEntity;
import de.hsos.swa.filesave.download.entity.FileStorageDownload;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@Path("api/download/list")
@Transactional
public class DownloadFilesResource {

    @Inject
    private SecurityIdentity securityIdentity;

    @Inject
    private FileStorageDownload fileStorage;

    /**
     * Creates a JSON-Resopnse that represents the Contents of the 
     * requestet folder
     * @param subPath the folder that is supposed to be listed relative to the users root dir
     * @return A JSON containing information what files and folders exist in the folder of the user files dir
     */
    @GET
    @Path("files")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    public Response getFileList(@QueryParam("path") String subPath){
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();
        fileStorage.createRootDir(username); //does nothing if present already
        String filestoragePath = (subPath != null) ? username + "/files/" + subPath : username + "/files/";

        List<FileListEntity> fileList = fileStorage.listFolderFiles(filestoragePath, username + "/files/");
        if(fileList == null)
            return Response.status(404).build();
        List<FileListDTO> dtoList = fileList.stream().map(FileListDTO::toDTO).toList();
        
        return Response.ok(dtoList).build();
    }

    /**
     * Creates a JSON-Resopnse that represents the Contents of the 
     * requestet folder
     * @param subPath the folder that is supposed to be listed relative to the shared root dir
     * @return A JSON containing information what files and folders exist in the folder of shared
     */
    @GET
    @Path("shared")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSharedFileList(@QueryParam("path") String subPath){
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();
        fileStorage.createRootDir(username); //does nothing if present already
        String filestoragePath = (subPath != null) ? "shared/" + subPath : "shared/";

        List<FileListEntity> fileList = fileStorage.listFolderFiles(filestoragePath, "shared/");
        if(fileList == null)
            return Response.status(404).build();
        List<FileListDTO> dtoList = fileList.stream().map(FileListDTO::toDTO).toList();
        
        return Response.ok(dtoList).build();
    }

    /**
     * Creates a JSON-Resopnse that represents the Contents of the 
     * requestet folder
     * @param subPath the folder that is supposed to be listed relative to the shared root dir
     * @return A JSON containing information what files and folders exist in the folder of shared
     */
    @GET
    @Path("gallery")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGalleryFileList(@QueryParam("path") String subPath){
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();
        fileStorage.createRootDir(username); //does nothing if present already

        String filestoragePath = username + "/gallery/";

        List<FileListEntity> fileList = fileStorage.listFolderFiles(filestoragePath, username + "/gallery/");
        if(fileList == null)
            return Response.status(404).entity("Could not find requested files").build();
        List<FileListDTO> dtoList = fileList.stream().map(FileListDTO::toDTO).toList();
        
        return Response.ok(dtoList).build();
    }

    @GET
    @Path("tags")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_JSON)
    public Response getFilesByTag(@QueryParam("tags") List<String> tags){
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();

        List<FileListEntity> files = new ArrayList<>();
        for(String tag: tags){
            List<FileListEntity> entities = fileStorage.listFilesByTag(tag, username);
            for(FileListEntity entity: entities){
                //add if not already existent in files
                for(FileListEntity exitisting: files){
                    if (entity.equals(exitisting))
                        files.add(entity);
                }
            }
        }
        return Response.ok(files).build();
    }
}
