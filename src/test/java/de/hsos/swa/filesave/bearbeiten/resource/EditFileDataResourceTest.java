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
import de.hsos.swa.filesave.gateway.database.TagRepository;
import de.hsos.swa.filesave.gateway.database.UserRepository;
import de.hsos.swa.filesave.security.entity.UserEntity;
import de.hsos.swa.filesave.gateway.database.FileDataRepository;
import de.hsos.swa.filesave.shared.Filetype;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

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
    UserRepository userRepository;
    @Inject
    EntityManager em;

    @BeforeEach
    void setup(){
        QuarkusTransaction.requiringNew().run(() -> {
            UserEntity userEntity = new UserEntity("Merlin");
            userRepository.createUser(userEntity);

            FileDataEntity entity = new FileDataEntity();
            entity.setFilename("tier.jpg");
            entity.setFilepath("user1/galery/");
            entity.setShared(false);
            entity.setFiletype(Filetype.JPG);
            fileDataRepository.addFile(entity, "Merlin");
            
            tagRepository.createTag("Hund");
            tagRepository.createTag("Katze");
    });
    }

    /* 
    @AfterEach
    void tearDown() {
        QuarkusTransaction.requiringNew().run(() -> {
            em.createQuery("DELETE FROM FileData_Tag").executeUpdate();

            em.createQuery("DELETE FROM Tag").executeUpdate();
            em.createQuery("DELETE FROM FileData").executeUpdate();
        });
    }
        */

    @Test
    void testEditTagsSuccess(){
        
        List<TagDTO> tags = new ArrayList<>();
        tags.add(new TagDTO("Hund", List.of()));
        tags.add(new TagDTO("Katze", List.of()));

        FileDataReducedForEditDTO validFileData = new FileDataReducedForEditDTO("tier.jpg", 
        "user1/galery/", tags);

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
        "user1/galery/", tags);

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
        tags.add(new TagDTO("Hund", List.of()));
        tags.add(new TagDTO("Katze", List.of()));
        tags.add(new TagDTO("Tier", List.of()));

        FileDataReducedForEditDTO validFileData = new FileDataReducedForEditDTO("tier.jpg", 
        "user1/galery/", tags);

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
        "user1/galery/", tags);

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

}
