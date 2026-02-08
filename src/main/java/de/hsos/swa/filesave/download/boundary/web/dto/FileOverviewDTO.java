package de.hsos.swa.filesave.download.boundary.web.dto;

import de.hsos.swa.filesave.download.entity.FileListEntity;

public record FileOverviewDTO(String name, String path, boolean isFolder) {
    public static FileOverviewDTO toDto(FileListEntity entity){
        return new FileOverviewDTO(entity.getFileName(), entity.getFilePath(), entity.isFolder());
    }
}
