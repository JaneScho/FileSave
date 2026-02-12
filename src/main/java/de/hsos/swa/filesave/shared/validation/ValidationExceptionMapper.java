package de.hsos.swa.filesave.shared.validation;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * @author Chantal Westenberg
 */
@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException>{
    @Override
    public Response toResponse(ConstraintViolationException exception) {
        String errorMessage = "Validation failed: " + exception.getMessage();
        return Response.status(Response.Status.BAD_REQUEST)
                       .entity(errorMessage)
                       .type(MediaType.TEXT_PLAIN)
                       .build();
    }

}