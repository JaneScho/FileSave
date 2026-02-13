package de.hsos.swa.filesave.gateway;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.gateway.database.FileDataRepository;
import de.hsos.swa.filesave.gateway.database.TagRepository;
import de.hsos.swa.filesave.gateway.database.UserRepository;
import de.hsos.swa.filesave.security.entity.UserEntity;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

/**
 * These tests are used to check if the implementation of the {@Link FileDataRepository} is working as expected.
 * 
 * @author Chantal Westenberg
 */
@QuarkusTest
public class FileDataRepositoryTest {

    @Inject
    FileDataRepository fileDataRepository;
    @Inject
    TagRepository tagRepository;
    @Inject
    UserRepository userRepository;

    @Test
    @TestTransaction
    void testCreateAndGetFileDataWithoutTags(){
        UserEntity userEntity = new UserEntity("merlin");
        userRepository.createUser(userEntity);

        String filename = "urlaub.jpg";
        String filepath = "merlin/gallery/";
        boolean shared = false;
        String filetype = ".jpg";

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);
        entity.setTags(List.of());

        //Test add:
        FileDataEntity newFileDataEntity = fileDataRepository.addFile(entity, "merlin");

        assertEquals(filename, newFileDataEntity.getFilename());
        assertEquals(filepath, newFileDataEntity.getFilepath());
        assertEquals(shared, newFileDataEntity.isShared());
        assertEquals(filetype, newFileDataEntity.getFiletype());
        assertEquals("merlin", newFileDataEntity.getOwner());
 
        assertNotNull(newFileDataEntity.getTags());
        assertEquals(0, newFileDataEntity.getTags().size());

        //Test get:
        FileDataEntity existingFileDataEntity = fileDataRepository.getFileById(filename, filepath);
        assertNotNull(existingFileDataEntity);
        assertEquals(shared, existingFileDataEntity.isShared());
        assertEquals(filetype, existingFileDataEntity.getFiletype());
        assertEquals("merlin", existingFileDataEntity.getOwner());

        assertNotNull(existingFileDataEntity.getTags());
        assertEquals(0, existingFileDataEntity.getTags().size());

    }

    @Test
    @TestTransaction
    void testCreateFileWithNoneExistingOwner(){
        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        String filetype = ".jpg";

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        //Test add:
        FileDataEntity newFileDataEntity = fileDataRepository.addFile(entity, "Merlin");

        assertNull(newFileDataEntity);
    }

    @Test
    @TestTransaction
    void testEditTags1(){

        UserEntity userEntity = new UserEntity("Merlin");
        userRepository.createUser(userEntity);

        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        String filetype = ".jpg";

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

        fileDataRepository.addFile(entity, "Merlin");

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
        UserEntity userEntity = new UserEntity("Merlin");
        userRepository.createUser(userEntity);

        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        String filetype = ".jpg";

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

        fileDataRepository.addFile(entity, "Merlin");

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
    void testEditTagsWithNewTags(){

        UserEntity userEntity = new UserEntity("Merlin");
        userRepository.createUser(userEntity);

        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        String filetype = ".jpg";

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        List<TagEntity> tags = new ArrayList<>();
        entity.setTags(tags);

        fileDataRepository.addFile(entity, "Merlin");

        List<TagEntity> newTags = new ArrayList<>();
        String content = "Hamster";
        TagEntity newTag = new TagEntity(content);
        newTags.add(newTag);

        FileDataEntity changedDataEntity = fileDataRepository.editTags(filename, filepath, newTags);
 
        assertNotNull(changedDataEntity.getTags());
        assertEquals(1, changedDataEntity.getTags().size());

        Set<String> tagContents = changedDataEntity.getTags().stream()
                                                    .map(TagEntity::getTagInhalt)
                                                    .collect(Collectors.toSet());
        assertTrue(tagContents.contains(content));

        //Test get:
        FileDataEntity existingFileDataEntity = fileDataRepository.getFileById(filename, filepath);

        assertNotNull(existingFileDataEntity.getTags());
        assertEquals(1, existingFileDataEntity.getTags().size());

        Set<String> existingTagContents = existingFileDataEntity.getTags().stream()
                                                                .map(TagEntity::getTagInhalt)
                                                                .collect(Collectors.toSet());

         assertTrue(existingTagContents.contains(content));
    }


    @Test
    @TestTransaction
    void testDeleteFileData(){
        UserEntity userEntity = new UserEntity("Merlin");
        userRepository.createUser(userEntity);

        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        String filetype = ".jpg";

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        fileDataRepository.addFile(entity, "Merlin");
    
        boolean deleted = fileDataRepository.deleteFile(filename, filepath);

        assertTrue(deleted);

        FileDataEntity after = fileDataRepository.getFileById(filename, filepath);
        assertNull(after);
    }

    @Test
    @TestTransaction
    void testFindByTagIsOwner1(){
        UserEntity userEntity = new UserEntity("Merlin");
        userRepository.createUser(userEntity);

        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        String filetype = ".jpg";

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        fileDataRepository.addFile(entity, "Merlin");

         String content1 = "Hund";
        TagEntity newTag1 = tagRepository.createTag(content1);

        List<TagEntity> tags = new ArrayList<>();
        tags.add(newTag1);

        fileDataRepository.editTags(filename, filepath, tags);

        List<FileDataEntity> foundFiles = fileDataRepository.searchByTag(newTag1, "Merlin");

        assertEquals(1, foundFiles.size());

    }

    @Test
    @TestTransaction
    void testFindByTagIsOwner2(){
        UserEntity userEntity = new UserEntity("Merlin");
        userRepository.createUser(userEntity);

        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        String filetype = ".jpg";

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        fileDataRepository.addFile(entity, "Merlin");

         String content1 = "Hund";
        TagEntity newTag1 = tagRepository.createTag(content1);

        List<FileDataEntity> foundFiles = fileDataRepository.searchByTag(newTag1, "Merlin");

        assertEquals(0, foundFiles.size());

    }

    @Test
    @TestTransaction
    void testFindByTagIsOwner3(){
        UserEntity userEntity = new UserEntity("Merlin");
        userRepository.createUser(userEntity);

        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        String filetype = ".jpg";

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        fileDataRepository.addFile(entity, "Merlin");

        String filename2 = "hund.jpg";
        boolean shared2 = false;
        String filetype2 = ".jpg";

        FileDataEntity entity2 = new FileDataEntity();
        entity2.setFilename(filename2);
        entity2.setFilepath(filepath);
        entity2.setShared(shared2);
        entity2.setFiletype(filetype2);

        fileDataRepository.addFile(entity2, "Merlin");

        String content1 = "Hund";
        TagEntity newTag1 = tagRepository.createTag(content1);

        List<TagEntity> tags = new ArrayList<>();
        tags.add(newTag1);

        fileDataRepository.editTags(filename, filepath, tags);
        fileDataRepository.editTags(filename2, filepath, tags);

        List<FileDataEntity> foundFiles = fileDataRepository.searchByTag(newTag1, "Merlin");

        assertEquals(2, foundFiles.size());

    }

    @Test
    @TestTransaction
    void testFindByTagIsNotOwner(){
        UserEntity userEntity = new UserEntity("Merlin");
        userRepository.createUser(userEntity);

        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = false;
        String filetype = ".jpg";

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        fileDataRepository.addFile(entity, "Merlin");

         String content1 = "Hund";
        TagEntity newTag1 = tagRepository.createTag(content1);

        List<TagEntity> tags = new ArrayList<>();
        tags.add(newTag1);

        fileDataRepository.editTags(filename, filepath, tags);

        List<FileDataEntity> foundFiles = fileDataRepository.searchByTag(newTag1, "Evelyn");

        assertEquals(0, foundFiles.size());

    }

    @Test
    @TestTransaction
    void testFindByTagShared(){
        UserEntity userEntity = new UserEntity("Merlin");
        userRepository.createUser(userEntity);

        String filename = "tier.jpg";
        String filepath = "user1/galery/";
        boolean shared = true;
        String filetype = ".jpg";

        FileDataEntity entity = new FileDataEntity();
        entity.setFilename(filename);
        entity.setFilepath(filepath);
        entity.setShared(shared);
        entity.setFiletype(filetype);

        fileDataRepository.addFile(entity, "Merlin");

         String content1 = "Hund";
        TagEntity newTag1 = tagRepository.createTag(content1);

        List<TagEntity> tags = new ArrayList<>();
        tags.add(newTag1);

        fileDataRepository.editTags(filename, filepath, tags);

        List<FileDataEntity> foundFiles = fileDataRepository.searchByTag(newTag1, "Evelyn");

        assertEquals(1, foundFiles.size());

    }
}
