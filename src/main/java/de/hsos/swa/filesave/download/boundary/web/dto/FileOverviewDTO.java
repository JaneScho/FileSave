package de.hsos.swa.filesave.download.boundary.web.dto;

import java.util.List;

import de.hsos.swa.filesave.download.entity.FileListEntity;

public record FileOverviewDTO(String name, String path, boolean isFolder, List<String> tags) {
    public static FileOverviewDTO toDto(FileListEntity entity){
        return new FileOverviewDTO(entity.getFileName(), entity.getFilePath(), entity.isFolder(), entity.getTags());
    }
}
