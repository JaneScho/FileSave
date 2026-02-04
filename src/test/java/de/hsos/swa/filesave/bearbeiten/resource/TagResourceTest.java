package de.hsos.swa.filesave.bearbeiten.resource;

import org.junit.jupiter.api.Test;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagInputDTO;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class TagResourceTest {

    @Test
    void testCreateTag(){
        String content = "Hund";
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
    void testCreateInvalidTagContent(){
        String content = "  Hund";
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
