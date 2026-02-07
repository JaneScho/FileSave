package de.hsos.swa.filesave.upload.boundary.rs;

import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.jboss.resteasy.reactive.RestForm;

import de.hsos.swa.filesave.upload.boundary.dto.UploadResponseDTO;
import de.hsos.swa.filesave.upload.entity.DuplicateFileMethod;
import de.hsos.swa.filesave.upload.entity.FileStorageUpload;
import de.hsos.swa.filesave.upload.entity.FileUploadData;
import de.hsos.swa.filesave.upload.entity.ImageType;
import de.hsos.swa.filesave.upload.entity.ImageUploadData;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.io.File;
import java.util.List;

@RequestScoped
@Path("/api/upload")
@Consumes(MediaType.MULTIPART_FORM_DATA)
@Produces(MediaType.APPLICATION_JSON)
@SecurityRequirement(name = "Keycloak")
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
    @Path("/galery")
    public Response uploadToGalery(@RestForm("file")File imageFile,
    @RestForm("filename") String filename,
    @RestForm("duplicateMethod") DuplicateFileMethod duplicateFileMethod,
    @RestForm("tags") List<String> tagNames){

        ImageType type = determineImageType(filename);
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

        return Response.ok().entity(UploadResponseDTO.imageUploadResponseDTO(uploadedImage, uriInfo)).build();
    }

    @POST
    @Path("/shared")
    public Response uploadToShared(@RestForm("file")File file,
    @RestForm("filename") String filename,
    @RestForm("filetype") String filetype,
    @RestForm("filepath") String filepath,
    @RestForm("duplicateMethod") DuplicateFileMethod duplicateFileMethod,
    @RestForm("tags") List<String> tagNames){


        FileUploadData extraData = new FileUploadData(filepath, 
        securityIdentity.getPrincipal().getName(), 
        filename, 
        filetype, //TODO: maybe use an Enum here?
        tagNames, 
        duplicateFileMethod); 

        FileUploadData uploadedFile = fileStorageUpload.uploadFileToShared(file, extraData);

        if(uploadedFile == null){
            return Response.status(Response.Status.CONFLICT).entity("File Upload failed.").build();
        }

        return Response.ok().entity(UploadResponseDTO.fileUploadResponseDTO(uploadedFile, true, uriInfo)).build();
    }

    @POST
    @Path("/files")
    public Response uploadToPrivate(@RestForm("file")File file,
    @RestForm("filename") String filename,
    @RestForm("filepath") String filepath,
    @RestForm("filetype") String filetype,
    @RestForm("duplicateMethod") DuplicateFileMethod duplicateFileMethod,
    @RestForm("tags") List<String> tagNames){

        FileUploadData extraData = new FileUploadData(
        filepath, 
        securityIdentity.getPrincipal().getName(), 
        filename, 
        filetype, //TODO: maybe use an Enum here?
        tagNames, 
        duplicateFileMethod); 

        FileUploadData uploadedFile = fileStorageUpload.uploadFileToUserDir(file, extraData);

        if(uploadedFile == null){
            return Response.status(Response.Status.CONFLICT).entity("File Upload failed.").build();
        }

        return Response.ok().entity(UploadResponseDTO.fileUploadResponseDTO(uploadedFile, false, uriInfo)).build();

    }

    //TODO: potentially refactor this method out of boundary?
    private ImageType determineImageType(String filename){
        if(filename == null) return null;

        String lower = filename.toLowerCase();
        if(lower.endsWith(".png")) return ImageType.IMAGE_PNG;
        if(lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return ImageType.IMAGE_JPEG;
        return null;
    }
}
