package de.hsos.swa.filesave.gateway.database;

import java.util.Collection;
import java.util.List;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagRepoInterface;
import de.hsos.swa.filesave.download.gateway.dbAcl.DownloadTagRepo;
import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;
import de.hsos.swa.filesave.upload.gateway.dbAcl.UploadTagRepo;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

/**
 * This repository is used for operations on the database concerning the {@Link TagJPAEntity}
 * 
 * @author Chantal Westenberg
 */
@ApplicationScoped
public class TagRepository implements TagRepoInterface, DownloadTagRepo, UploadTagRepo{

    private EntityManager em;

    @Inject
    public TagRepository(EntityManager em){
        this.em = em;
    }

    @Override
    public TagEntity createTagInUpload( @ValidTagInputConstraint String tagInhalt){
        return this.createTag(tagInhalt);
    }

    @Override
    public Collection<TagEntity> searchTags(String search, int limit){
        String queryStr = "SELECT t FROM Tag t WHERE LOWER(t.tagInhalt) LIKE LOWER(:searchTerm)";

        TypedQuery<TagJPAEntity> query = em.createQuery(queryStr, TagJPAEntity.class);

        query.setParameter("searchTerm", search + "%");
        query.setMaxResults(limit);
        return query.getResultList().stream().map(TagEntity::toEntity).toList();
    }

    @Override
    public Collection<TagEntity> getAllTags(int limit, int offset){
        String queryStr = "SELECT t FROM Tag t";
        TypedQuery<TagJPAEntity> query = em.createQuery(queryStr, TagJPAEntity.class);
        query.setFirstResult(offset);
        query.setMaxResults(limit);
        return query.getResultList().stream().map(TagEntity::toEntity).toList();
    }

    @Override
    public TagEntity getTagById(String tagContent){
        return TagEntity.toEntity(em.find(TagJPAEntity.class, tagContent));
    }

    @Override
    public TagEntity createTag(@ValidTagInputConstraint String tagInhalt){
        List<TagJPAEntity> existingTags = em.createQuery(
        "SELECT t FROM Tag t WHERE LOWER(t.tagInhalt) = LOWER(:content)", TagJPAEntity.class)
        .setParameter("content", tagInhalt.trim())
        .getResultList();

        if(existingTags.isEmpty()){
            TagJPAEntity newTag = new TagJPAEntity();
            newTag.setTagInhalt(tagInhalt);
            em.persist(newTag);
            Log.info("All tags: " + getAllTags(20, 0));
            return TagEntity.toEntity(newTag);
        } else {
            return TagEntity.toEntity(existingTags.get(0));
        }
        
    }
    
}
