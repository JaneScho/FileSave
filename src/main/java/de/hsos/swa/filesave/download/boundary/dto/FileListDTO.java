package de.hsos.swa.filesave.download.boundary.dto;

import java.util.List;

import de.hsos.swa.filesave.download.entity.FileListEntity;
import de.hsos.swa.filesave.download.entity.Tag;

/**
 * @author Jannes Schophuis
 */
public record FileListDTO(String filename, String filepath,
        boolean isFolder, List<String> tags) {

    public static FileListDTO toDTO(FileListEntity entity) {
        return new FileListDTO(entity.getFileName(),
                entity.getFilePath(),
                entity.isFolder(),
                entity.getTags().stream().map(Tag::toString).toList());
    }
}
