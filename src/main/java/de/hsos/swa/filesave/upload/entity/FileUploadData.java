package de.hsos.swa.filesave.upload.entity;

import java.util.List;

/**
 * @author Jannes Schophuis
 */
public class FileUploadData {

    private String path;
    private String uploaderUserName;
    private String fileName;
    private String fileType;
    private List<String> tags;
    private DuplicateFileMethod duplicateMethod;

    public FileUploadData(String path, String uploaderUserName, String fileName, String fileType, List<String> tags,
            DuplicateFileMethod duplicateMethod) {
        setPath(path);
        this.uploaderUserName = uploaderUserName;
        this.fileName = fileName;
        this.fileType = fileType;
        this.tags = tags;
        this.duplicateMethod = duplicateMethod;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        if (path.length() > 1 && path.charAt(0) == '/') {
            path = path.substring(1);
        }
        if (path.length() > 0 && path.charAt(path.length() - 1) != '/') {
            path = path.concat("/");
        }
        this.path = path;
    }

    public String getUploaderUserName() {
        return uploaderUserName;
    }

    public void setUploaderUserName(String uploaderUserName) {
        this.uploaderUserName = uploaderUserName;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public DuplicateFileMethod getDuplicateMethod() {
        return duplicateMethod;
    }

    public void setDuplicateMethod(DuplicateFileMethod duplicateMethod) {
        this.duplicateMethod = duplicateMethod;
    }
}
