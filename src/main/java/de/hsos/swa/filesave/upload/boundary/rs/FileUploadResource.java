package de.hsos.swa.filesave.upload.boundary.rs;

import java.io.File;
import java.util.List;

import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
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
import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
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
    @Fallback(fallbackMethod = "uploadToGalleryFallback")
    @Operation(
        summary = "Uploads a file into the gallery",
        description = "This Endpoint is used to upload a file into the gallery folder of a user"
    )
    @APIResponses(
        value = {
            @APIResponse(
                responseCode = "200",
                description = "Upload successfull",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UploadResponseDTO.class))
            ),
            @APIResponse(
                responseCode = "403",
                description = "Access denied",
                content = @Content( mediaType = "text/plain")
            ),
            @APIResponse(
                responseCode = "400",
                description = "Invalid Upload data",
                content = @Content( mediaType = "text/plain")
            ),
            @APIResponse(
                responseCode = "409",
                description = "Upload failed",
                content = @Content( mediaType = "text/plain")
            )
        }
    )
    @Counted(value = "upload_to_gallery_total", description = "How many times did a file get uploaded to gallery")
    @Timed(value = "upload_to_gallery_time", description = "Time taken to upload a file to gallery")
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
    @Fallback(fallbackMethod = "uploadFallback")
    @Operation(
        summary = "Uploads a file into the shared folder",
        description = "This Endpoint is used to upload a file into the shared folder of a user"
    )
    @APIResponses(
        value = {
            @APIResponse(
                responseCode = "200",
                description = "Upload successfull",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UploadResponseDTO.class))
            ),
            @APIResponse(
                responseCode = "403",
                description = "Access denied",
                content = @Content( mediaType = "text/plain")
            ),
            @APIResponse(
                responseCode = "400",
                description = "Invalid Upload data",
                content = @Content( mediaType = "text/plain")
            ),
            @APIResponse(
                responseCode = "409",
                description = "Upload failed",
                content = @Content( mediaType = "text/plain")
            )
        }
    )
    @Counted(value = "upload_to_shared_total", description = "How many times did a file get uploaded to shared")
    @Timed(value = "upload_to_shared_time", description = "Time taken to upload a file to shared")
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
    @Fallback(fallbackMethod = "uploadFallback")
    @Operation(
        summary = "Uploads a file into the files folder",
        description = "This Endpoint is used to upload a file into the files folder of a user"
    )
    @APIResponses(
        value = {
            @APIResponse(
                responseCode = "200",
                description = "Upload successfull",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UploadResponseDTO.class))
            ),
            @APIResponse(
                responseCode = "403",
                description = "Access denied",
                content = @Content( mediaType = "text/plain")
            ),
            @APIResponse(
                responseCode = "400",
                description = "Invalid Upload data",
                content = @Content( mediaType = "text/plain")
            ),
            @APIResponse(
                responseCode = "409",
                description = "Upload failed",
                content = @Content( mediaType = "text/plain")
            )
        }
    )
    @Counted(value = "upload_to_files_total", description = "How many times did a file get uploaded to files")
    @Timed(value = "upload_to_files_time", description = "Time taken to upload a file to files")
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

    @Consumes(MediaType.APPLICATION_JSON)
    public Response uploadFallback(@RestForm("file")File file,
                                    @RestForm("filename") String filename,
                                    @RestForm("filepath") String filepath,
                                    @RestForm("filetype") String filetype,
                                    @RestForm("duplicateMethod") DuplicateFileMethod duplicateFileMethod,
                                    @RestForm("tags") List<String> tagNames) {

        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                        .entity("Service Unavailable, please try again later.")
                        .build();
    }

    @Consumes(MediaType.APPLICATION_JSON)
    public Response uploadToGalleryFallback(@RestForm("file")File file,
                                            @RestForm("filename") String filename,
                                            @RestForm("filetype") String filetype,
                                            @RestForm("filepath") String filepath,
                                            @RestForm("duplicateMethod") DuplicateFileMethod duplicateFileMethod,
                                            @RestForm("tags") List<String> tagNames) {
                                        
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                        .entity("Service Unavailable, please try again later.")
                        .build();
    }

    private ImageType determineImageType(String filename){
        if(filename == null) return null;

        String lower = filename.toLowerCase();
        if(lower.endsWith(".png")) return ImageType.IMAGE_PNG;
        if(lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return ImageType.IMAGE_JPEG;
        return null;
    }
}
