package de.hsos.swa.filesave.download.boundary.web;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import de.hsos.swa.filesave.download.boundary.rest.DonwloadFileResource;
import de.hsos.swa.filesave.download.boundary.web.dto.FileOverviewDTO;
import de.hsos.swa.filesave.download.entity.FileListEntity;
import de.hsos.swa.filesave.download.entity.FileStorageDownload;
import de.hsos.swa.filesave.shared.securityAdapter.AccessChecker;
import de.hsos.swa.filesave.shared.securityAdapter.SecurityData;
import io.quarkus.logging.Log;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@RequestScoped
@Path("/files")
public class FilesWebResource {

    @Inject
    Template filesHtml;

    @Inject
    Template errorHtml;

    @Inject
    private DonwloadFileResource fileResource;
    @Inject
    private FileStorageDownload fileStorage;
    @Inject
    private SecurityIdentity securityIdentity;
    @Inject
    private AccessChecker accessChecker;

    @GET
    @RolesAllowed({"user"})
    public TemplateInstance getFiles(@QueryParam("p") String pathQuery) {
        String username = securityIdentity.getPrincipal().getName();

        //cleaning up query param
        pathQuery = cleanQueryPath(pathQuery);
        if (pathQuery.contains("/../") || pathQuery.contains("../")
                || pathQuery.contains("/..") || pathQuery.equals("..")) {
            return errorHtml.data("error", "Angefragter Pfad ist nicht erlaubt");
        }

        String path = (username + "/files/" + pathQuery).replace("\\", "/");
        //security
        Log.info("Pre check path: " + path);
        SecurityData securityData = new SecurityData("", path, username);
        if (!accessChecker.hasAccess(securityData)) {
            return errorHtml.data("error", "403 Zugriff nicht erlaubt");
        }

        if(fileStorage.listFolderFiles("", username + "/files/") == null){
            fileStorage.createRootDir(username);
        }

        List<FileListEntity> fileEntityList = fileStorage.listFolderFiles(pathQuery, username + "/files/");
        if (fileEntityList == null) {
            return errorHtml.data("error", "404 - Konnte angefragten Ordner nicht finden");
        }
        //need to create a new arrayList because of unsupported operation when just toList() called
        List<FileOverviewDTO> fileList = new ArrayList(fileEntityList.stream().map(FileOverviewDTO::toDto).toList());

        if (!pathQuery.isBlank()) {
            String upPath = getUpFolderPath(path, username + "/files");
            Log.info("Up path: " + upPath);
            fileList.add(0, new FileOverviewDTO("..", upPath, true));
        }

        return filesHtml.data("username", username)
                .data("files", fileList)
                .data("path", path);
    }

    @POST
    @Path("download")
    @RolesAllowed({"user"})
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response downloadFileFromWeb(@FormParam("filePath") String filepath,
            @FormParam("fileName") String fileName) {
        Log.info("attempting download: " + filepath + fileName);
        //security
        String username = securityIdentity.getPrincipal().getName();
        SecurityData securityData = new SecurityData(fileName, filepath, username);
        if (!accessChecker.hasAccess(securityData)) {
            return Response.status(Status.FORBIDDEN).entity("Zugriff nicht erlaubt").build();
        }
        //username is already in filepath
        return fileResource.getUserFileInternal("", filepath, fileName);
    }

    private String getUpFolderPath(String fullPath, String rootFolder) {
        fullPath = fullPath.replace(rootFolder, ""); //cut root folder from path
        if(fullPath.charAt(fullPath.length()-1) == '/')
            fullPath = fullPath.substring(0,fullPath.lastIndexOf('/')); //cut off closing /
        int seperator = fullPath.lastIndexOf('/');
        if (seperator == -1) {
            return fullPath;
        }

        return fullPath.substring(0, seperator);
    }

    private String cleanQueryPath(String pathQuery) {
        if (pathQuery != null && !pathQuery.isBlank()) {
            pathQuery = pathQuery.replace("\\", "/");

            if (pathQuery.charAt(0) == '/')
                pathQuery = pathQuery.replaceFirst("/", "");

            pathQuery = Paths.get(pathQuery).normalize().toString();
            if (pathQuery.charAt(pathQuery.length() - 1) != '/')
                pathQuery = pathQuery.concat("/");
        } else if (pathQuery == null) {
            pathQuery = "";
        }
        return pathQuery;
    }
}
