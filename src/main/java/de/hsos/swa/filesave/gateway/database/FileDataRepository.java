package de.hsos.swa.filesave.gateway.database;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import de.hsos.swa.filesave.bearbeiten.entity.EditFileDataInterface;
import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.download.gateway.dbAcl.DownloadFileDataRepo;
import de.hsos.swa.filesave.security.entity.FileAccessDataEntity;
import de.hsos.swa.filesave.security.entity.FileAccessDataRepoInterface;
import de.hsos.swa.filesave.upload.gateway.dbAcl.FileUploadDatabaseRepoInterface;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@ApplicationScoped
public class FileDataRepository implements EditFileDataInterface, FileAccessDataRepoInterface, FileUploadDatabaseRepoInterface, DownloadFileDataRepo{

    private EntityManager em;
    private UserRepository userRepository;

    @Inject
    public FileDataRepository(EntityManager em,
    UserRepository userRepository){
        this.em = em;
        this.userRepository = userRepository;
    }
    
    public Optional<FileAccessDataEntity> getFileAccessData(String filename, String filepath){
        FileId id = new FileId(filename, filepath);
        FileDataJPAEntity fileData = em.find(FileDataJPAEntity.class, id);

        if(fileData != null){
            return Optional.ofNullable(FileAccessDataEntity.Converter.toFileAccessData(fileData));
        }

        return Optional.empty();
    }
    //Upload Interface:
    //TODO: parameters might change depending on the other code
    //Not sure -> maybe I should use a converter?
    @Override
    @Transactional
    public FileDataEntity addFile(@Valid FileDataEntity fileDataEntity, String ownerName){

        Optional<UserJPAEntity> owner = this.userRepository.getUserJPA(ownerName);

        
        if(owner.isPresent()){
                FileDataJPAEntity jpaEntity = new FileDataJPAEntity(
                fileDataEntity.getFilename(), fileDataEntity.getFilepath(),
                fileDataEntity.isShared(), fileDataEntity.getFiletype(),
                owner.get(), fileDataEntity.isInGallery()
            );
            Log.info(fileDataEntity.getTags());
            List<String> tagIds = fileDataEntity.getTags().stream().map(TagEntity::getTagInhalt)
                                                .filter(Objects::nonNull)
                                                .toList();

            List<TagJPAEntity> validJpaTags = new ArrayList<>();
            Log.info("valid tags "+ validJpaTags);

            if(!tagIds.isEmpty()){
                validJpaTags = em.createQuery(
                    "SELECT t FROM Tag t WHERE t.tagInhalt IN :ids", TagJPAEntity.class
                )
                .setParameter("ids", tagIds)
                .getResultList();
            }

            jpaEntity.setTags(validJpaTags);
            
            em.persist(jpaEntity);

            return FileDataEntity.Converter.toFileData(jpaEntity);
        } else {
            return null;
        }

    }

    public FileDataEntity getFileById(String filename, String filepath){
        FileId id = new FileId(filename, filepath);
        FileDataJPAEntity fileData = em.find(FileDataJPAEntity.class, id);

        if(fileData != null){
            return FileDataEntity.Converter.toFileData(fileData);
        }

        return null;
    }

    //Download Interface:
    
    public List<FileDataEntity> searchByTag(TagEntity tag, String username){
       List<FileDataJPAEntity> foundJPAFiles = em.createQuery(
        "SELECT f FROM FileData f JOIN f.tags t WHERE t.tagInhalt = :tagInhalt AND (f.owner.username = :username OR f.shared = true)", FileDataJPAEntity.class)
        .setParameter("tagInhalt", tag.getTagInhalt())
        .setParameter("username", username)
        .getResultList(); 

        return foundJPAFiles.stream()
        .map(FileDataEntity.Converter::toFileData)
        .toList();
    }


    //Edit Interface:
    //Still need to test
    @Override
    @Transactional
    public FileDataEntity editTags(String filename, String filepath, @Valid List<TagEntity> tags){
        FileId id = new FileId(filename, filepath);
        FileDataJPAEntity fileData = em.find(FileDataJPAEntity.class, id);

        if(fileData == null){
            return null;
        }

        List<String> tagIds = tags.stream().map(TagEntity::getTagInhalt)
        .filter(Objects::nonNull)
        .toList();

        List<TagJPAEntity> validJpaTags = new ArrayList<>();

        if(!tagIds.isEmpty()){
            validJpaTags = em.createQuery(
                "SELECT t FROM Tag t WHERE t.tagInhalt IN :ids", TagJPAEntity.class
            )
            .setParameter("ids", tagIds)
            .getResultList();
        }
        fileData.setTags(validJpaTags);

        return FileDataEntity.Converter.toFileData(fileData);
    }

    @Override
    @Transactional
    public boolean deleteFile(String filename, String filepath){
        FileId id = new FileId(filename, filepath);
        FileDataJPAEntity fileData = em.find(FileDataJPAEntity.class, id);

        if(fileData != null){
            em.remove(fileData);
            //return true;
        }

        return true;
    }

    

}
