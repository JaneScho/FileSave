package de.hsos.swa.filesave.upload.boundary.dto;

import java.util.List;

import de.hsos.swa.filesave.shared.hateoas.LinkDTO;
import de.hsos.swa.filesave.upload.entity.FileUploadData;
import de.hsos.swa.filesave.upload.entity.ImageUploadData;
import jakarta.ws.rs.core.UriInfo;

/**
 * @author Chantal Westenberg & edited by Jannes Schophuis
 */
public record UploadResponseDTO(
    String filename,
    String filepath,
    String owner,
    boolean shared,
    List<String> tags,
    List<LinkDTO> links
) {

    public static UploadResponseDTO imageUploadResponseDTO(ImageUploadData uploadData, UriInfo uriInfo){

        String filepath = "filestorage/" + uploadData.getUploaderUserName() + "/images";

        List<LinkDTO> links = LinkDTO.imageLinks(uriInfo, uploadData.getImageName(), filepath);
        return new UploadResponseDTO(uploadData.getImageName(), 
        filepath, 
        uploadData.getUploaderUserName(), 
        false,
        uploadData.getTags(),
        links);
    }

    //TODO: fileUploadResponse
 
    public static UploadResponseDTO fileUploadResponseDTO(FileUploadData uploadData, boolean shared, UriInfo uriInfo){
        String filepath;
        if(shared){
            filepath = "filestorage/shared";
        } else {
            filepath = uploadData.getUploaderUserName() + uploadData.getPath(); //TODO: Path logic
        }

        List<LinkDTO> links = LinkDTO.fileLinks(uriInfo, uploadData.getFileName(), filepath);
        return new UploadResponseDTO(uploadData.getFileName(), 
        filepath, 
        uploadData.getUploaderUserName(), 
        shared,
        uploadData.getTags(),
        links);
    }

}
