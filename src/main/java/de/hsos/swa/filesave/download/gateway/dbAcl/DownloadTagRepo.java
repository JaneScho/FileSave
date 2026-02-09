package de.hsos.swa.filesave.download.gateway.dbAcl;

import java.util.Collection;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;

public interface DownloadTagRepo {
    Collection<TagEntity> searchTags(String search, int limit);
}
