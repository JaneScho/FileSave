package de.hsos.swa.filesave.bearbeiten.resource;

import static io.restassured.RestAssured.given;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.FileDataReducedForDeleteDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.FileDataReducedForEditDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagDTO;
import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.bearbeiten.gateway.TagRepository;
import de.hsos.swa.filesave.gateway.FileDataRepository;
import de.hsos.swa.filesave.shared.Filetype;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.core.Response;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;

@QuarkusTest
public class EditFileDataResourceTest {

    @Inject
    FileDataRepository fileDataRepository;
    @Inject
    TagRepository tagRepository;
    @Inject
    EntityManager em;

    private long tagId1;
    private long tagId2;

    @BeforeEach
    void setup(){
        QuarkusTransaction.requiringNew().run(() -> {
        FileDataEntity entity = new FileDataEntity();
        entity.setFilename("tier.jpg");
        entity.setFilepath("user1/galery/");
        entity.setShared(false);
        entity.setFiletype(Filetype.JPG);
        fileDataRepository.addFile(entity);
        
        TagEntity t1 = tagRepository.createTag("Hund");
        TagEntity t2 = tagRepository.createTag("Katze");

        this.tagId1 = t1.getId();
        this.tagId2 = t2.getId();
    });
    }

    @Test
    void testEditTagsSuccess(){
        
        List<TagDTO> tags = new ArrayList<>();
        tags.add(new TagDTO(tagId1, "Hund", List.of()));
        tags.add(new TagDTO(tagId2, "Katze", List.of()));

        FileDataReducedForEditDTO validFileData = new FileDataReducedForEditDTO("tier.jpg", 
        "user1/galery/", tags, List.of());

        given()
        .contentType(ContentType.JSON)
        .body(validFileData)
    .when()
        .put("/api/bearbeiten")
    .then()
    .log().all()
        .statusCode(200) // Changed from 201 to 200 to match Response.ok()
        .body("filename", is("tier.jpg"))
        .body("filepath", is("user1/galery/"))
        .body("tags.tag", containsInAnyOrder("Hund", "Katze"));

    }

    @Test
    void testEditTagsSuccessNoTags(){
        List<TagDTO> tags = new ArrayList<>();

        FileDataReducedForEditDTO validFileData = new FileDataReducedForEditDTO("tier.jpg", 
        "user1/galery/", tags, List.of());

        given()
        .contentType(ContentType.JSON)
        .body(validFileData)
    .when()
        .put("/api/bearbeiten")
    .then()
    .log().all()
        .statusCode(200) // Changed from 201 to 200 to match Response.ok()
        .body("filename", is("tier.jpg"))
        .body("filepath", is("user1/galery/"))
        .body("tags", hasSize(0));
        
    }

    @Test
    void testEditTagsInvalidTags(){
        List<TagDTO> tags = new ArrayList<>();
        tags.add(new TagDTO(tagId1, "Hund", List.of()));
        tags.add(new TagDTO(tagId2, "Katze", List.of()));
        tags.add(new TagDTO(10L, "Tier", List.of()));

        FileDataReducedForEditDTO validFileData = new FileDataReducedForEditDTO("tier.jpg", 
        "user1/galery/", tags, List.of());

        given()
        .contentType(ContentType.JSON)
        .body(validFileData)
    .when()
        .put("/api/bearbeiten")
    .then()
    .log().all()
        .statusCode(200)
        .body("filename", is("tier.jpg"))
        .body("filepath", is("user1/galery/"))
        .body("tags", hasSize(2))
        .body("tags.tag", containsInAnyOrder("Hund", "Katze"));
    }

    @Test
    void testEditTagsInvalidTagList(){
        List<TagDTO> tags = null;

        FileDataReducedForEditDTO validFileData = new FileDataReducedForEditDTO("tier.jpg", 
        "user1/galery/", tags, List.of());

        given()
        .contentType(ContentType.JSON)
        .body(validFileData)
    .when()
        .put("/api/bearbeiten")
    .then()
    .log().all()
        .statusCode(400)
        .body(containsString("Fehlende Tag Daten"));
    }

    @Test 
    void testDeleteFileSuccess(){
        FileDataReducedForDeleteDTO dto = new FileDataReducedForDeleteDTO("tier.jpg", "user1/galery/");
        
        given()
        .contentType(ContentType.JSON)
        .body(dto)
        .when()
        .delete("/api/bearbeiten")
        .then()
        .statusCode(204);
    }

    
    @Test 
    void testDeleteFileInvalidId(){
        FileDataReducedForDeleteDTO dto = new FileDataReducedForDeleteDTO(null, "user1/galery/");
        
        given()
        .contentType(ContentType.JSON)
        .body(dto)
        .when()
        .delete("/api/bearbeiten")
        .then()
        .statusCode(400);
    }

    @Test 
    void testDeleteFileNonExistentId(){
        FileDataReducedForDeleteDTO dto = new FileDataReducedForDeleteDTO("hund.jpg", "user1/galery/");
        
        given()
        .contentType(ContentType.JSON)
        .body(dto)
        .when()
        .delete("/api/bearbeiten")
        .then()
        .statusCode(404)
        .body(containsString("File not found"));
    }

}
