package de.hsos.swa.filesave.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.gateway.database.TagRepository;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;

/**
 * These tests are used to check if the implementation of the {@Link TagRepository} is working as expected.
 * 
 * @author Chantal Westenberg
 */
@QuarkusTest
public class TagRepositoryTest {

    @Inject
    TagRepository tagRepository;

    @Inject
    EntityManager em;

    @BeforeEach
    @Transactional
    void cleanDatabase() {
        em.createNativeQuery("DELETE FROM filedata_tag").executeUpdate();
        em.createQuery("DELETE FROM FileData").executeUpdate();
        em.createQuery("DELETE FROM Tag").executeUpdate();
        
        em.createQuery("DELETE FROM App_User").executeUpdate();
        
        em.flush();
        em.clear();
    }

    @Test
    @TestTransaction
    void testCreateAndGetTag(){
        String content = "Urlaub";
        TagEntity newTag = tagRepository.createTag(content);

        assertNotNull(newTag.getTagInhalt());
        assertEquals(content, newTag.getTagInhalt());


        TagEntity existingTag = tagRepository.getTagById(newTag.getTagInhalt());
        assertNotNull(existingTag);
        assertEquals(content, existingTag.getTagInhalt());
    }

    @Test
    @TestTransaction
    void testCreateInvalidTag(){
        String content = " Urlaub";

        Exception exception = assertThrows(ConstraintViolationException.class, () -> {
            tagRepository.createTag(content);
        });
    }

    @Test
    @TestTransaction
    void testGetAllTags(){

        Collection<TagEntity> tagContents = new ArrayList<>();
        tagContents.add(tagRepository.createTag("Urlaub"));
        tagContents.add(tagRepository.createTag("Strand"));
        tagContents.add(tagRepository.createTag("Sommer"));
        tagContents.add(tagRepository.createTag("Natur"));
        tagContents.add(tagRepository.createTag("Wald"));
        tagContents.add(tagRepository.createTag("Spanien"));
        tagContents.add(tagRepository.createTag("Portugal"));

        Collection<TagEntity> tags1 = tagRepository.getAllTags(3, 0);
        assertTrue(tags1.size() == 3);

        Collection<TagEntity> tags2 = tagRepository.getAllTags(3, 3);
        assertTrue(tags2.size() == 3);

        Collection<TagEntity> tags3 = tagRepository.getAllTags(3, 6);
        assertEquals(1, tags3.size());

        List<TagEntity> allFetched = new ArrayList<>();
        allFetched.addAll(tags1);
        allFetched.addAll(tags2);
        allFetched.addAll(tags3);

        assertEquals(7, allFetched.size());
        assertTrue(allFetched.containsAll(tagContents), "The combined pages should match the created tags");
    }

    @Test
    @TestTransaction
    void testSearchTags(){

        Collection<TagEntity> tagContents = new ArrayList<>();
        tagRepository.createTag("Urlaub");
        tagRepository.createTag("Strand");
        tagRepository.createTag("Sommer");
        tagRepository.createTag("Natur");
        tagContents.add(tagRepository.createTag("Wald"));
        tagRepository.createTag("Meer");
        tagContents.add(tagRepository.createTag("Winter"));

        Collection<TagEntity> foundTags = tagRepository.searchTags("W", 10);
        assertTrue(foundTags.size() == 2);

        assertTrue(foundTags.containsAll(tagContents), "The combined pages should match the created tags");
    }

    @Test
    @TestTransaction
    void testAddDoubleTags(){
        tagRepository.createTag("Urlaub");
        tagRepository.createTag("Urlaub");

        Collection<TagEntity> foundTags = tagRepository.getAllTags(10, 0);
        assertEquals(1, foundTags.size());
    }


}
