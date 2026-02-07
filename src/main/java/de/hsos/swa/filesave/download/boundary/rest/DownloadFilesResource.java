package de.hsos.swa.filesave.download.boundary.rest;

import java.util.List;

import de.hsos.swa.filesave.download.boundary.dto.FileListDTO;
import de.hsos.swa.filesave.download.entity.FileListEntity;
import de.hsos.swa.filesave.download.entity.FileStorageDownload;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("api/download/files")
@Transactional
public class DownloadFilesResource {

    @Inject
    private FileStorageDownload fileStorage;

    /**
     * Creates a JSON-Resopnse that represents the Contents of the 
     * requestet folder
     * @param folderPath the folder that is supposed to be listed relative to the users root dir
     * @return A JSON containing information what files and folders exist in the folder
     */
    @GET
    @Path("list")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getFileList(@QueryParam("path") String folderPath){
        //TODO add user recognition to define root folder
        String userName = "";
        if(folderPath == null || folderPath.isBlank())
            folderPath = userName + "/";

        List<FileListEntity> fileList = fileStorage.listFolderFiles(folderPath);
        if(fileList == null)
            return Response.status(404).build();
        List<FileListDTO> dtoList = fileList.stream().map(FileListDTO::toDTO).toList();
        
        return Response.ok(dtoList).build();
    }

}
