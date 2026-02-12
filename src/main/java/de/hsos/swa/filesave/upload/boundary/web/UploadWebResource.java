package de.hsos.swa.filesave.upload.boundary.web;

import java.nio.file.Paths;

import de.hsos.swa.filesave.shared.securityAdapter.AccessChecker;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;

/**
 * @author Jannes Schophuis
 */
@RequestScoped
@Path("/upload")
public class UploadWebResource {
    @Inject
    Template uploadHtml;
    @Inject
    Template errorHtml;
    @Inject
    private SecurityIdentity securityIdentity;
    @Inject
    private AccessChecker accessChecker;
    
    @GET
    @RolesAllowed({"user"})
    public TemplateInstance getUploadPage(@QueryParam("p") String uploadPath, @QueryParam("t") String endpoint){
        String username = securityIdentity.getPrincipal().getName();
        boolean sharedSelected = false;
        boolean filesSelected = false;
        boolean gallerySelected = false;

        if(endpoint == null) endpoint = "files";
        switch(endpoint){
            case "shared" -> sharedSelected = true;
            case "gallery" -> gallerySelected = true;
            default -> filesSelected = true;
        }
        

        uploadPath = cleanQueryPath(uploadPath);
        if (uploadPath.contains("/../") || uploadPath.contains("../")
                || uploadPath.contains("/..") || uploadPath.equals("..")) {
            return errorHtml.data("error", "Angefragter Pfad ist nicht erlaubt");
        }

        
        return uploadHtml.data("username", username)
            .data("sharedSelected", sharedSelected).data("filesSelected", filesSelected).data("gallerySelected", gallerySelected);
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
