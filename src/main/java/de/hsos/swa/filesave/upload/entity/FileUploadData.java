package de.hsos.swa.filesave.upload.entity;

import java.util.List;

public class FileUploadData {
    private String path;
    private String uploaderUserName;
    private String fileName;
    private String fileType;
    private List<String> tags;
    private DuplicateFileMethod duplicateMethod;
}
