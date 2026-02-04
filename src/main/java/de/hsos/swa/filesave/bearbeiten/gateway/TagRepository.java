package de.hsos.swa.filesave.bearbeiten.gateway;

import java.util.Collection;
import java.util.List;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagRepoInterface;
import de.hsos.swa.filesave.gateway.TagJPAEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class TagRepository implements TagRepoInterface{

    private EntityManager em;

    @Inject
    public TagRepository(EntityManager em){
        this.em = em;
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
    public TagEntity getTagById(Long id){
        return TagEntity.toEntity(em.find(TagJPAEntity.class, id));
    }

    @Override
    @Transactional
    public TagEntity createTag(String tagInhalt){
        List<TagJPAEntity> existingTags = em.createQuery(
        "SELECT t FROM Tag t WHERE LOWER(t.tagInhalt) = LOWER(:content)", TagJPAEntity.class)
        .setParameter("content", tagInhalt.trim())
        .getResultList();

        if(existingTags.isEmpty()){
            TagJPAEntity newTag = new TagJPAEntity();
            newTag.setTagInhalt(tagInhalt);
            em.persist(newTag);
            return TagEntity.toEntity(newTag);
        } else {
            return TagEntity.toEntity(existingTags.get(0));
        }
        
    }
    
}
