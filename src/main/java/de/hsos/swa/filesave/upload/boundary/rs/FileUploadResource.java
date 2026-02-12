package de.hsos.swa.filesave.upload.boundary.rs;

import java.io.File;
import java.util.List;

import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.jboss.resteasy.reactive.RestForm;

import de.hsos.swa.filesave.shared.hateoas.LinkDTO;
import de.hsos.swa.filesave.shared.hateoas.LinkGeneratorService;
import de.hsos.swa.filesave.upload.boundary.dto.UploadResponseDTO;
import de.hsos.swa.filesave.upload.entity.DuplicateFileMethod;
import de.hsos.swa.filesave.upload.entity.FileStorageUpload;
import de.hsos.swa.filesave.upload.entity.FileUploadData;
import de.hsos.swa.filesave.upload.entity.ImageType;
import de.hsos.swa.filesave.upload.entity.ImageUploadData;
import io.quarkus.logging.Log;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.core.UriInfo;

/**
 * @author Chantal Westenberg & edited by Jannes Scophuis
 */
@RequestScoped
@Path("/api/upload")
@Consumes(MediaType.MULTIPART_FORM_DATA)
@Produces(MediaType.APPLICATION_JSON)
@SecurityRequirement(name = "Keycloak")
@Transactional()
public class FileUploadResource {

    @Context
    private UriInfo uriInfo;

    private final SecurityIdentity securityIdentity;
    private FileStorageUpload fileStorageUpload;

    @Inject
    public FileUploadResource(SecurityIdentity securityIdentity,
                                FileStorageUpload fileStorageUpload){
        this.securityIdentity = securityIdentity;
        this.fileStorageUpload = fileStorageUpload;
    }

    @POST
    @Path("/gallery")
    @RolesAllowed({"user"})
    public Response uploadToGalery(@RestForm("file")File imageFile,
    @RestForm("filename") String filename,
    @RestForm("filetype") String fileType,
    @RestForm("duplicateMethod") DuplicateFileMethod duplicateFileMethod,
    @RestForm("tags") List<String> tagNames){

    
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();

        ImageType type = determineImageType(fileType);
        if(type == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Unsupported Filetype").build();
        }

        ImageUploadData extrData = new ImageUploadData(filename, 
        securityIdentity.getPrincipal().getName(), 
        type, 
        tagNames, 
        duplicateFileMethod);

        ImageUploadData uploadedImage = fileStorageUpload.uploadImage(imageFile, extrData);

        if(uploadedImage == null){
            return Response.status(Response.Status.CONFLICT).entity("Image Upload failed.").build();
        }

        List<LinkDTO> links = LinkGeneratorService.generateLinksForFile(uriInfo, filename, "", "gallery");

        return Response.ok().entity(UploadResponseDTO.imageUploadResponseDTO(uploadedImage, links)).build();
    }

    @POST
    @Path("/shared")
    @RolesAllowed({"user"})
    public Response uploadToShared(@RestForm("file")File file,
    @RestForm("filename") String filename,
    @RestForm("filetype") String filetype,
    @RestForm("filepath") String filepath,
    @RestForm("duplicateMethod") DuplicateFileMethod duplicateFileMethod,
    @RestForm("tags") List<String> tagNames){
        Log.info("duplicate: " + duplicateFileMethod);

        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();

        FileUploadData extraData = new FileUploadData(filepath, 
        username, 
        filename, 
        filetype,
        tagNames, 
        duplicateFileMethod); 

        FileUploadData uploadedFile = fileStorageUpload.uploadFileToShared(file, extraData);

        if(uploadedFile == null){
            return Response.status(Response.Status.CONFLICT).entity("File Upload failed.").build();
        }

        List<LinkDTO> links = LinkGeneratorService.generateLinksForFile(uriInfo, filename, filepath, "shared");
        return Response.ok().entity(UploadResponseDTO.fileUploadResponseDTO(uploadedFile, links)).build();
    }

    @POST
    @Path("/files")
    @RolesAllowed({"user"})
    public Response uploadToPrivate(@RestForm("file")File file,
    @RestForm("filename") String filename,
    @RestForm("filepath") String filepath,
    @RestForm("filetype") String filetype,
    @RestForm("duplicateMethod") DuplicateFileMethod duplicateFileMethod,
    @RestForm("tags") List<String> tagNames){
        
        String username = securityIdentity.getPrincipal().getName();
        if (username == null || username.isBlank()) 
            return Response.status(Status.FORBIDDEN).build();

        if(filepath == null || filepath.isBlank())
            filepath = "";

        FileUploadData extraData = new FileUploadData(
        filepath, 
        securityIdentity.getPrincipal().getName(), 
        filename, 
        filetype, 
        tagNames, 
        duplicateFileMethod); 
        Log.info(file);
        FileUploadData uploadedFile = fileStorageUpload.uploadFileToUserDir(file, extraData);

        if(uploadedFile == null){
            return Response.status(Response.Status.CONFLICT).entity("File Upload failed.").build();
        }

        List<LinkDTO> links = LinkGeneratorService.generateLinksForFile(uriInfo, filename, filepath, "files");
        return Response.ok().entity(UploadResponseDTO.fileUploadResponseDTO(uploadedFile, links)).build();

    }

    private ImageType determineImageType(String filename){
        if(filename == null) return null;

        String lower = filename.toLowerCase();
        if(lower.endsWith(".png")) return ImageType.IMAGE_PNG;
        if(lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return ImageType.IMAGE_JPEG;
        return null;
    }
}
