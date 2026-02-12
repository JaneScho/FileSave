package de.hsos.swa.filesave.security.boundary.res;

import java.util.Optional;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

import de.hsos.swa.filesave.security.boundary.dto.PrincipalDTO;
import de.hsos.swa.filesave.security.boundary.dto.UserDTO;
import de.hsos.swa.filesave.security.control.UserService;
import de.hsos.swa.filesave.security.entity.UserEntity;
import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * This Restresource was implemented based on code created by R. Roosmann
 * @author Chantal Westenberg
 */
@Path("/api/auth")
@RequestScoped
@SecurityRequirement(name = "Keycloak")
@Produces(MediaType.APPLICATION_JSON)
public class AuthenticationResource {

    private final SecurityIdentity securityIdentity;
    private UserService userService;

    @Inject
    public AuthenticationResource(SecurityIdentity securityIdentity,
                                    UserService userService){
        this.securityIdentity = securityIdentity;
        this.userService = userService;
    }

    /**
     * This method defines the REST-Endpoint used to authenticate a user.
     * @return the name of the user if the authentication was successfull
     */
    @GET
    @Authenticated
    @Path("/whoami")
    @Operation(
        summary = "Returns a limited amount of Tags based on a search String",
        description = "This Endpoint returns the needed information from the principal."
    )
    @APIResponses(
        value = { 
            @APIResponse(
                responseCode = "200",
                description = "Successful LogIn",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = PrincipalDTO.class))
            )
        }
    )
    @Counted(value = "logIns_total", description = "How many times did someone LogIn")
    @Timed(value = "logIn_time", description = "Time taken to logIn")
    public Response user(){
        PrincipalDTO principalDTO = new PrincipalDTO(securityIdentity.getPrincipal().getName());
        return Response.ok(principalDTO).build();
    }

    @POST
    @RolesAllowed("admin")
    @Operation(
        summary = "Used to create new Users",
        description = "This Endpoint is used to create new Users in the database."
    )
    @APIResponses(
        value = { 
            @APIResponse(
                responseCode = "201",
                description = "Successfully created user.",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDTO.class))
            ),
            @APIResponse(
                responseCode = "400",
                description = "Invalid User Data",
                content = @Content(
                    mediaType = "text/plain"
                )
            ),
            @APIResponse(
                responseCode = "204",
                description = "Could not create User"
            ),
                @APIResponse(
                        responseCode = "403",
                        description = "Access denied",
                        content = @Content(mediaType = "text/plain")
                )
        }
    )
    @Counted(value = "users_created_total", description = "How many times did a user get created")
    @Timed(value = "users_created_time", description = "Time taken to create user")
    public Response addUser(@RequestBody @Valid UserDTO userDTO){
        if(userDTO == null || userDTO.username() == null){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalide User Daten").build();
        }

        UserEntity newUser = UserDTO.toEntity(userDTO);

        Optional<UserEntity> createdUser = this.userService.createUser(newUser);
        if(createdUser.isPresent()){
            return Response.status(Response.Status.CREATED)
                            .entity(UserDTO.toDTO(createdUser.get())).build();
        }

        return Response.status(Response.Status.CONFLICT).entity("Failed to create User").build();
    }

}
