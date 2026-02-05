package de.hsos.swa.filesave.upload.gateway;

import java.io.File;

import de.hsos.swa.filesave.upload.entity.FileStorageUpload;
import de.hsos.swa.filesave.upload.entity.FileUploadData;
import de.hsos.swa.filesave.upload.entity.ImageUploadData;


public class FileUploadRepo implements FileStorageUpload{

    @Override
    public FileUploadData uploadFileToUserDir(File uploadedFile, FileUploadData extraData) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public FileUploadData uploadFileToShared(File uploadedFile, FileUploadData extraData) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ImageUploadData uploadImage(File uploadedFile, ImageUploadData extraData) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
}
