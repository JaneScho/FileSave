package de.hsos.swa.filesave.upload.entity;

import java.util.List;

public class ImageUploadData {
    private String imageName;
    private String uploaderUserName;
    private ImageType imageType;
    private List<String> tags;
    private DuplicateFileMethod duplicateMethod;
}

