package de.hsos.swa.filesave.download.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.json.bind.annotation.JsonbProperty;

/**
 * @author Jannes Schophuis
 */
public class FileListEntity {

    @JsonbProperty("fileName")
    private String fileName = "unbekannt";

    @JsonbProperty("filePath")
    private String filePath = "/";

    private List<Tag> tags = new ArrayList<>();

    private boolean isFolder = false;

    public FileListEntity(String fileName, String filePath, boolean isFolder, List<String> tags) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.isFolder = isFolder;
        setTags(tags);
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

    public List<Tag> getTags() {
        return this.tags;
    }

    public void setTags(List<String> tags) {
        for(String tag: tags){
            this.tags.add(new Tag(tag));
        }
    }

}
