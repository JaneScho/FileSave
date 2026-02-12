package de.hsos.swa.filesave.shared.apiConfig;

import jakarta.ws.rs.core.Application;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.info.Info;

@OpenAPIDefinition(
        /* 
        tags = {
                @Tag(name="Tag management", description="Resource to manage files")
        }, */
        info = @Info(
                title = "FileSave with Quarkus",
                description = "FileSave resources Open API documentation",
                version = "0.0.1"
        )

)
public class OpenAPIConfig extends Application {
}
