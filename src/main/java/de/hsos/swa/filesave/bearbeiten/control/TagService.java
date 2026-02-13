package de.hsos.swa.filesave.bearbeiten.control;

import java.util.Collection;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagRepoInterface;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/**
 * @author Chantal Westenberg
 */
@ApplicationScoped
public class TagService {

    private TagRepoInterface tagRepoInterface;

    @Inject
    public TagService(TagRepoInterface tagRepoInterface){
        this.tagRepoInterface = tagRepoInterface;
    }

    public Collection<TagEntity> searchTags(String search, int limit){
        return this.tagRepoInterface.searchTags(search, limit);
    }

    public Collection<TagEntity> getAllTags(int limit, int offset){
        return this.tagRepoInterface.getAllTags(limit, offset);
    }

    public TagEntity getTagById(String tagContent){
        return this.tagRepoInterface.getTagById(tagContent);
    }

    @Transactional(rollbackOn = Exception.class)
    public TagEntity createTag(String tagInhalt){
        return this.tagRepoInterface.createTag(tagInhalt);
    }
}
