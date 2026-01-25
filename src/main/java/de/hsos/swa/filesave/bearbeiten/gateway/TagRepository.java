package de.hsos.swa.filesave.bearbeiten.gateway;

import java.util.Collection;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagRepoInterface;
import de.hsos.swa.filesave.gateway.TagJPAEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

//TODO: write test for existing code
@ApplicationScoped
public class TagRepository implements TagRepoInterface{

    private EntityManager em;

    @Inject
    public TagRepository(EntityManager em){
        this.em = em;
    }

    @Override
    public Collection<TagEntity> getAllTags(){
        String queryStr = "SELECT t FROM Tag t";
        TypedQuery<TagJPAEntity> query = em.createQuery(queryStr, TagJPAEntity.class);
        return query.getResultList().stream().map(TagEntity::toEntity).toList();
    }

    @Override
    public TagEntity getTagById(Long id){
        return TagEntity.toEntity(em.find(TagJPAEntity.class, id));
    }

    @Override
    @Transactional
    public TagEntity createTag(String tagInhalt){
        TagJPAEntity newTag = new TagJPAEntity();
        newTag.setTagInhalt(tagInhalt);
        em.persist(newTag);
        return TagEntity.toEntity(newTag);
    }
    
}
