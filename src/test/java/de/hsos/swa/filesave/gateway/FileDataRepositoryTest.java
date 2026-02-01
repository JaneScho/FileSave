package de.hsos.swa.filesave.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.bearbeiten.gateway.TagRepository;
import de.hsos.swa.filesave.shared.Filetype;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
public class FileDataRepositoryTest {

    @Inject
    FileDataRepository fileDataRepository;
    @Inject
    TagRepository tagRepository;

    @Test
    @TestTransaction
    void testCreateAndGetFileDataWithoutTags(){
        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        Filetype filetype = Filetype.JPG;

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        //Test add:
        FileDataEntity newFileDataEntity = fileDataRepository.addFile(entity);

        assertEquals(filename, newFileDataEntity.getFilename());
        assertEquals(filepath, newFileDataEntity.getFilepath());
        assertEquals(shared, newFileDataEntity.isShared());
        assertEquals(filetype, newFileDataEntity.getFiletype());
 
        assertNotNull(newFileDataEntity.getTags());
        assertEquals(0, newFileDataEntity.getTags().size());

        //Test get:
        FileDataEntity existingFileDataEntity = fileDataRepository.getFileById(filename, filepath);
        assertNotNull(existingFileDataEntity);
        assertEquals(shared, existingFileDataEntity.isShared());
        assertEquals(filetype, existingFileDataEntity.getFiletype());

        assertNotNull(existingFileDataEntity.getTags());
        assertEquals(0, existingFileDataEntity.getTags().size());

    }

    @Test
    @TestTransaction
    void testCreateAndGetFileDataWithTags(){
        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        Filetype filetype = Filetype.JPG;

        String content1 = "Hund";
        TagEntity newTag1 = tagRepository.createTag(content1);
        String content2 = "Katze";
        TagEntity newTag2 = tagRepository.createTag(content2);

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        List<TagEntity> tags = new ArrayList<>();
        tags.add(newTag1);
        tags.add(newTag2);
        entity.setTags(tags);

        //Test add:
        FileDataEntity newFileDataEntity = fileDataRepository.addFile(entity);

        assertEquals(filename, newFileDataEntity.getFilename());
        assertEquals(filepath, newFileDataEntity.getFilepath());
        assertEquals(shared, newFileDataEntity.isShared());
        assertEquals(filetype, newFileDataEntity.getFiletype());
 
        assertNotNull(newFileDataEntity.getTags());
        assertEquals(2, newFileDataEntity.getTags().size());

        Set<String> tagContents = newFileDataEntity.getTags().stream()
        .map(TagEntity::getTagInhalt)
        .collect(Collectors.toSet());
        assertTrue(tagContents.contains(content1));
        assertTrue(tagContents.contains(content2));

        //Test get:
        FileDataEntity existingFileDataEntity = fileDataRepository.getFileById(filename, filepath);
        assertNotNull(existingFileDataEntity);
        assertEquals(shared, existingFileDataEntity.isShared());
        assertEquals(filetype, existingFileDataEntity.getFiletype());

        assertNotNull(existingFileDataEntity.getTags());
        assertEquals(2, existingFileDataEntity.getTags().size());

        Set<String> existingTagContents = existingFileDataEntity.getTags().stream()
        .map(TagEntity::getTagInhalt)
        .collect(Collectors.toSet());
        assertTrue(existingTagContents.contains(content1));
        assertTrue(existingTagContents.contains(content2));

    }

    @Test
    @TestTransaction
    void testEditTags1(){
        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        Filetype filetype = Filetype.JPG;

        String content1 = "Hund";
        TagEntity newTag1 = tagRepository.createTag(content1);
        String content2 = "Katze";
        TagEntity newTag2 = tagRepository.createTag(content2);

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        List<TagEntity> tags = new ArrayList<>();
        tags.add(newTag1);
        tags.add(newTag2);
        entity.setTags(tags);

        fileDataRepository.addFile(entity);

        String content3 = "Hamster";
        TagEntity newTag3 = tagRepository.createTag(content3);
        tags.add(newTag3);

        FileDataEntity changedDataEntity = fileDataRepository.editTags(filename, filepath, tags);
 
        assertNotNull(changedDataEntity.getTags());
        assertEquals(3, changedDataEntity.getTags().size());

        Set<String> tagContents = changedDataEntity.getTags().stream()
        .map(TagEntity::getTagInhalt)
        .collect(Collectors.toSet());
        assertTrue(tagContents.contains(content1));
        assertTrue(tagContents.contains(content2));
        assertTrue(tagContents.contains(content3));

        //Test get:
        FileDataEntity existingFileDataEntity = fileDataRepository.getFileById(filename, filepath);

        assertNotNull(existingFileDataEntity.getTags());
        assertEquals(3, existingFileDataEntity.getTags().size());

        Set<String> existingTagContents = existingFileDataEntity.getTags().stream()
        .map(TagEntity::getTagInhalt)
        .collect(Collectors.toSet());
        assertTrue(existingTagContents.contains(content1));
        assertTrue(existingTagContents.contains(content2));
         assertTrue(tagContents.contains(content3));
    }

    @Test
    @TestTransaction
    void testEditTags2(){
        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        Filetype filetype = Filetype.JPG;

        String content1 = "Hund";
        TagEntity newTag1 = tagRepository.createTag(content1);
        String content2 = "Katze";
        TagEntity newTag2 = tagRepository.createTag(content2);

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        List<TagEntity> tags = new ArrayList<>();
        tags.add(newTag1);
        tags.add(newTag2);
        entity.setTags(tags);

        fileDataRepository.addFile(entity);

        tags.remove(newTag2);

        String content3 = "Hamster";
        TagEntity newTag3 = tagRepository.createTag(content3);
        tags.add(newTag3);

        FileDataEntity changedDataEntity = fileDataRepository.editTags(filename, filepath, tags);
 
        assertNotNull(changedDataEntity.getTags());
        assertEquals(2, changedDataEntity.getTags().size());

        Set<String> tagContents = changedDataEntity.getTags().stream()
        .map(TagEntity::getTagInhalt)
        .collect(Collectors.toSet());
        assertTrue(tagContents.contains(content1));
        assertTrue(tagContents.contains(content3));
        assertFalse(tagContents.contains(content2));

        //Test get:
        FileDataEntity existingFileDataEntity = fileDataRepository.getFileById(filename, filepath);

        assertNotNull(existingFileDataEntity.getTags());
        assertEquals(2, existingFileDataEntity.getTags().size());

        Set<String> existingTagContents = existingFileDataEntity.getTags().stream()
        .map(TagEntity::getTagInhalt)
        .collect(Collectors.toSet());
        assertTrue(existingTagContents.contains(content1));
        assertTrue(existingTagContents.contains(content3));
        assertFalse(existingTagContents.contains(content2));
        
    }

    
    @Test
    @TestTransaction
    void testDeleteFileData(){
        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        Filetype filetype = Filetype.JPG;

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        fileDataRepository.addFile(entity);
    
        boolean deleted = fileDataRepository.deleteFile(filename, filepath);
        assertTrue(deleted);

        FileDataEntity after = fileDataRepository.getFileById(filename, filepath);
        assertNull(after);
    }

}
