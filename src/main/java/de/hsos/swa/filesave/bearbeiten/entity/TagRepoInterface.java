package de.hsos.swa.filesave.bearbeiten.entity;

import java.util.Collection;

public interface TagRepoInterface {
    Collection<TagEntity> searchTags(String search, int limit);
    Collection<TagEntity> getAllTags(int limit, int offset);
    TagEntity getTagById(String tagContent);
    TagEntity createTag(String tagInhalt);
}
