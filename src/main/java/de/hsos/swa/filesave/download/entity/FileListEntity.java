package de.hsos.swa.filesave.download.entity;

import jakarta.json.bind.annotation.JsonbProperty;

public class FileListEntity {
    
    @JsonbProperty("fileName")
    private String fileName = "unbekannt";
    
    @JsonbProperty("filePath")
    private String filePath = "/";

    private boolean isFolder = false;

    public FileListEntity(String fileName, String filePath, boolean isFolder) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.isFolder = isFolder;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public boolean isFolder() {
        return isFolder;
    }

    public void setFolder(boolean isFolder) {
        this.isFolder = isFolder;
    }

}
