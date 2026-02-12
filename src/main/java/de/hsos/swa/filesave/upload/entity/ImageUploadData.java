package de.hsos.swa.filesave.upload.entity;

import java.util.List;

/**
 * @author Jannes Schophuis
 */
public class ImageUploadData {

    private String imageName;
    private String uploaderUserName;
    private ImageType imageType;
    private List<String> tags;
    private DuplicateFileMethod duplicateMethod;

    public ImageUploadData(String imageName, String uploaderUserName, ImageType imageType, List<String> tags,
            DuplicateFileMethod duplicateMethod) {
        this.imageName = imageName;
        this.uploaderUserName = uploaderUserName;
        this.imageType = imageType;
        this.tags = tags;
        this.duplicateMethod = duplicateMethod;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public String getUploaderUserName() {
        return uploaderUserName;
    }

    public void setUploaderUserName(String uploaderUserName) {
        this.uploaderUserName = uploaderUserName;
    }

    public ImageType getImageType() {
        return imageType;
    }

    public void setImageType(ImageType imageType) {
        this.imageType = imageType;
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
