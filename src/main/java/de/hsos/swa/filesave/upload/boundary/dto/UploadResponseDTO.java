package de.hsos.swa.filesave.upload.boundary.dto;

import java.util.List;

import de.hsos.swa.filesave.shared.hateoas.LinkDTO;
import de.hsos.swa.filesave.upload.entity.FileUploadData;
import de.hsos.swa.filesave.upload.entity.ImageUploadData;

/**
 * @author Chantal Westenberg & edited by Jannes Schophuis
 */
public record UploadResponseDTO(
    String filename,
    String filepath,
    String owner,
    List<String> tags,
    List<LinkDTO> links
) {

    public static UploadResponseDTO imageUploadResponseDTO(ImageUploadData uploadData, List<LinkDTO> links){
        return new UploadResponseDTO(uploadData.getImageName(), 
                            "none", 
                                    uploadData.getUploaderUserName(), 
                            uploadData.getTags(),
                            links);
    }

    public static UploadResponseDTO fileUploadResponseDTO(FileUploadData uploadData, List<LinkDTO> links){
        return new UploadResponseDTO(uploadData.getFileName(), 
        uploadData.getPath(),
        uploadData.getUploaderUserName(), 
        uploadData.getTags(),
        links);
    }
}
