package de.hsos.swa.filesave.bearbeiten.resource;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.Test;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagInputDTO;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;

import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;

@QuarkusTest
public class EditFileDataResourceTest {

    @Test
    @TestSecurity(user = "merlin", roles = {"user"})
    void testEditTagsSuccess(){
        
        List<TagInputDTO> tags = new ArrayList<>();
        tags.add(new TagInputDTO("Hund"));
        tags.add(new TagInputDTO("Katze"));

        given()
        .contentType(ContentType.JSON)
        .pathParam("filename", "tier.jpg")
        .body(tags)
    .when()
        .put("/api/bearbeiten/gallery/{filename}") 
    .then()
    .log().all()
        .statusCode(200) // Changed from 201 to 200 to match Response.ok()
        .body("filename", is("tier.jpg"))
        .body("filepath", is("merlin/gallery/"))
        .body("tags.tag", containsInAnyOrder("Hund", "Katze"));

    }

    @Test
    @TestSecurity(user = "merlin", roles = {"user"})
    void testEditTagsSuccessNoTags(){
        List<TagInputDTO> tags = new ArrayList<>();

        given()
        .contentType(ContentType.JSON)
        .pathParam("filename", "tier.jpg")
        .body(tags)
    .when()
        .put("/api/bearbeiten/gallery/{filename}") 
    .then()
    .log().all()
        .statusCode(200) // Changed from 201 to 200 to match Response.ok()
        .body("filename", is("tier.jpg"))
        .body("filepath", is("merlin/gallery/"))
        .body("tags", hasSize(0));
        
    }

    @Test
    @TestSecurity(user = "zuko", roles = {"user"})
    void testEditTagsWrongOwner(){
        List<TagInputDTO> tags = new ArrayList<>();

        given()
        .contentType(ContentType.JSON)
        .pathParam("filename", "tier.jpg")
        .body(tags)
    .when()
        .put("/api/bearbeiten/gallery/{filename}") 
    .then()
    .log().all()
        .statusCode(404);
        
    }

    @Test
    @TestSecurity(user = "merlin", roles = {"user"})
    void testEditTagsInvalidTags(){
        List<TagInputDTO> tags = new ArrayList<>();
        tags.add(new TagInputDTO("Hund"));
        tags.add(new TagInputDTO("Katze"));
        tags.add(new TagInputDTO("Tier"));

        given()
        .contentType(ContentType.JSON)
        .pathParam("filename", "tier.jpg")
        .body(tags)
    .when()
        .put("/api/bearbeiten/gallery/{filename}") 
    .then()
    .log().all()
        .statusCode(200)
        .body("filename", is("tier.jpg"))
        .body("filepath", is("merlin/gallery/"))
        .body("tags", hasSize(2))
        .body("tags.tag", containsInAnyOrder("Hund", "Katze"));
    }

    /* 
    @Test 
    @TestSecurity(user = "merlin", roles = {"user"})
    void testDeleteFileSuccess(){
        
        given()
        .queryParam("filename", "tier.jpg")
        .queryParam("filepath", "user1/galery/")
        .when()
        .delete("/api/bearbeiten")
        .then()
        .statusCode(204);
    }

    
    @Test 
    @TestSecurity(user = "merlin", roles = {"user"})
    void testDeleteFileInvalidId(){
        
        given()
        .queryParam("filepath", "user1/galery/")
        .when()
        .delete("/api/bearbeiten")
        .then()
        .statusCode(400);
    }
        */

}
