package de.hsos.swa.filesave.bearbeiten.resource;

import org.junit.jupiter.api.Test;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagInputDTO;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;

/**
 * These tests are used to check if the implementation of the {@Link TagResource} is working as expected.
 * 
 * @author Chantal Westenberg
 */
@QuarkusTest
public class TagResourceTest {

    @Test
    @TestTransaction
    @TestSecurity(user = "merlin", roles = {"user"})
    void testCreateTag(){
        String content = "Urlaub";
        TagInputDTO inputDTO = new TagInputDTO(content);

        given()
        .contentType(ContentType.JSON)
        .body(inputDTO)
        .when()
        .post("/api/tags")
        .then()
        .statusCode(201)
        .body("tag", is(content));
    }


    @Test
    @TestTransaction
    @TestSecurity(user = "merlin", roles = {"user"})
    void testCreateInvalidTagContent(){
        String content = "  Portugal";
        TagInputDTO invalidInputDTO = new TagInputDTO(content);

        given()
        .contentType(ContentType.JSON)
        .body(invalidInputDTO)
        .when()
        .post("/api/tags")
        .then()
        .statusCode(400)
        .body(containsString("Invalid tagContent"));
    }

}
