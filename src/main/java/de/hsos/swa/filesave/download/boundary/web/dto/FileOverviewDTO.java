package de.hsos.swa.filesave.download.boundary.web.dto;

import java.util.List;

import de.hsos.swa.filesave.download.boundary.dto.FileListDTO;
import de.hsos.swa.filesave.download.entity.FileListEntity;
import de.hsos.swa.filesave.download.entity.Tag;

/**
 * @author Jannes Schophuis
 */
public record FileOverviewDTO(String name, String path, boolean isFolder, List<String> tags) {
    public static FileOverviewDTO toDto(FileListEntity entity){
        return new FileOverviewDTO(entity.getFileName(), entity.getFilePath(), entity.isFolder(), entity.getTags().stream().map(Tag::toString).toList());
    }

    public static FileOverviewDTO toDto(FileListDTO entity){
        return new FileOverviewDTO(entity.filename(), entity.filepath(), entity.isFolder(), entity.tags());
    }
}
