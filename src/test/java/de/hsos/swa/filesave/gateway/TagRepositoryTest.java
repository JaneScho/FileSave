package de.hsos.swa.filesave.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;

import org.junit.jupiter.api.Test;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.bearbeiten.gateway.TagRepository;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
public class TagRepositoryTest {

    @Inject
    TagRepository tagRepository;

    @Test
    @TestTransaction
    void testCreateAndGetTag(){
        String content = "Hund";
        TagEntity newTag = tagRepository.createTag(content);

        assertNotNull(newTag.getId());
        assertEquals(content, newTag.getTagInhalt());


        TagEntity existingTag = tagRepository.getTagById(newTag.getId());
        assertNotNull(existingTag);
        assertEquals(content, existingTag.getTagInhalt());
    }

    @Test
    @TestTransaction
    void testGetAllTags(){

        tagRepository.createTag("Urlaub");
        tagRepository.createTag("Strand");

        Collection<TagEntity> tags = tagRepository.getAllTags();

        assertTrue(tags.size() >= 2);
    }

}
