package de.hsos.swa.filesave.bearbeiten.resource;

import static io.restassured.RestAssured.given;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.FileDataDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagDTO;
import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.bearbeiten.gateway.TagRepository;
import de.hsos.swa.filesave.gateway.FileDataRepository;
import de.hsos.swa.filesave.shared.Filetype;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class EditFileDataResourceTest {

    @Inject
    FileDataRepository fileDataRepository;
    @Inject
    TagRepository tagRepository;

    @BeforeEach
    @Transactional
    public void setup(){
        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        Filetype filetype = Filetype.JPG;

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        FileDataEntity newFileDataEntity = fileDataRepository.addFile(entity);

    }

    @Test
    @Transactional
    void testEditTagsSuccess(){
        String content1 = "Hund";
        TagEntity newTag1 = tagRepository.createTag(content1);
        String content2 = "Katze";
        TagEntity newTag2 = tagRepository.createTag(content2);

        List<TagDTO> tags = new ArrayList<>();
        tags.add(new TagDTO(newTag1.getId(), newTag1.getTagInhalt(), null));
        tags.add(new TagDTO(newTag2.getId(), newTag2.getTagInhalt(), null));

        FileDataDTO validFileData = new FileDataDTO("tier.jpg", 
        "user1/galery/", false, Filetype.JPG, tags, null);
        given()
        .contentType(ContentType.JSON)
        .body(validFileData)
        .when()
        .put("/api/bearbeiten")
        .then()
        .statusCode(201)
        .body("filename",is("tier.jpg"))
        .body("filepath", is("user1/galery/"))
        .body("shared", is(false))
        .body("filetype", is(Filetype.JPG))
        .body("tags."+newTag1.getId(), is(newTag1.getTagInhalt()))
        .body("tags."+newTag2.getId(), is(newTag2.getTagInhalt()));

    }

}
