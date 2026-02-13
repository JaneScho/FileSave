package de.hsos.swa.filesave.bearbeiten.entity;

import java.util.Collection;

import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;

/**
 * @author Chantal Westenberg
 */
public interface TagRepoInterface {
    Collection<TagEntity> searchTags(String search, int limit);
    Collection<TagEntity> getAllTags(int limit, int offset);
    TagEntity getTagById(String tagContent);
    TagEntity createTag(@ValidTagInputConstraint String tagInhalt);
}
