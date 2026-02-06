package de.hsos.swa.filesave.upload.entity;

public enum ImageType {
    IMAGE_JPEG(".jpeg"),
    IMAGE_PNG(".png");

    public String extension;

    ImageType(String extension) {
        this.extension = extension;
    }
}
