package de.hsos.swa.filesave.gateway;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import de.hsos.swa.filesave.bearbeiten.entity.EditFileDataInterface;
import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@ApplicationScoped
public class FileDataRepository implements EditFileDataInterface{

    public EntityManager em;

    @Inject
    public FileDataRepository(EntityManager em){
        this.em = em;
    }
    
    //Upload Interface:
    //TODO: parameters might change depending on the other code
    //Not sure -> maybe I should use a converter?
    @Transactional
    public FileDataEntity addFile(@Valid FileDataEntity fileDataEntity){
        FileDataJPAEntity jpaEntity = new FileDataJPAEntity(
            fileDataEntity.getFilename(), fileDataEntity.getFilepath(),
            fileDataEntity.isShared(), fileDataEntity.getFiletype()
        );

        /* 
        if(fileDataEntity.getTags() != null){
            List<TagJPAEntity> jpaTags = fileDataEntity.getTags().stream()
        .map(entity -> {return em.getReference(TagJPAEntity.class, entity.getId());} ).toList();
            jpaEntity.setTags(jpaTags);
        }
            */
        em.persist(jpaEntity);

        return FileDataEntity.Converter.toFileData(jpaEntity);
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
    //TODO: not sure, if needed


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

        List<Long> tagIds = tags.stream().map(TagEntity::getId)
        .filter(Objects::nonNull)
        .toList();

        List<TagJPAEntity> validJpaTags = new ArrayList<>();

        if(!tagIds.isEmpty()){
            validJpaTags = em.createQuery(
                "SELECT t FROM Tag t WHERE t.id IN :ids", TagJPAEntity.class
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
            return true;
        }

        return false;
    }

    

}
