package de.hsos.swa.filesave.upload.entity;

import java.io.File;

/**
 * @author Jannes Schophuis
 */
public interface FileStorageUpload {
    
    /**
     * Stores the passed file inside the systems file folder of the uploader, and if a path is
     * provided creates subfolders inside the user directory.
     * @param uploadedFile File to be stored
     * @param extraData Extra data for the file to associate it in the System
     * @return {@link FileUploadData} of File, with data where and how it is stored. {@link null} 
     * if File not stored
     */
    FileUploadData uploadFileToUserDir(File uploadedFile, FileUploadData extraData);

    /**
     * Stores the passed file inside the systems shared files folder. If a path is added, 
     * subfolders in shared will be created
     * @param uploadedFile File to be stored
     * @param extraData Extra data for the file to associate it in the System
     * @return {@link FileUploadData} of File, containing where and how it is stored (e.g. a renamed 
     * name in case of duplicates). null if File not stored
     */
    FileUploadData uploadFileToShared(File uploadedFile, FileUploadData extraData);
    
    /**
     * Stores the passed file inside the systems image folder of the uploader.
     * Accepts image files of type jpg/jpeg and png
     * @param uploadedFile File to be stored
     * @param extraData Extra data for the image file to associate it in the System
     * @return {@link ImageUploadData} of Image, containing where and how it is stored (e.g. a renamed 
     * name in cas of duplicates). {@link null} if File not stored
     */
    ImageUploadData uploadImage(File uploadedFile, ImageUploadData extraData);
}
