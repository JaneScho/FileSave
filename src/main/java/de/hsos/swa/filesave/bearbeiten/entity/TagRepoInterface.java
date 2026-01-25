package de.hsos.swa.filesave.bearbeiten.entity;

import java.util.Collection;

public interface TagRepoInterface {
    Collection<TagEntity> getAllTags();
    TagEntity getTagById(Long id);
    TagEntity createTag(String tagInhalt);
}
