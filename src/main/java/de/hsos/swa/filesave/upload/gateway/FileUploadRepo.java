package de.hsos.swa.filesave.upload.gateway;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import de.hsos.swa.filesave.upload.entity.DuplicateFileMethod;
import de.hsos.swa.filesave.upload.entity.FileStorageUpload;
import de.hsos.swa.filesave.upload.entity.FileUploadData;
import de.hsos.swa.filesave.upload.entity.ImageUploadData;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.RequestScoped;

@RequestScoped
public class FileUploadRepo implements FileStorageUpload {

    @ConfigProperty(name = "filestorage.path")
    String FILESTORAGE_PATH;

    @Override
    public FileUploadData uploadFileToUserDir(File uploadedFile, FileUploadData extraData) {
        String targetPath = FILESTORAGE_PATH + extraData.getUploaderUserName() + "/files/"
                + extraData.getPath() + extraData.getFileName() + extraData.getFileType();
        //TODO Write File data into DB
        Log.info("writing to: " + targetPath);
        return writeFile(uploadedFile, targetPath, extraData);
    }

    @Override
    public FileUploadData uploadFileToShared(File uploadedFile, FileUploadData extraData) {
        String targetPath = FILESTORAGE_PATH + "shared/" + extraData.getUploaderUserName() + "/"
                + extraData.getPath() + extraData.getFileName() + extraData.getFileType();
                //TODO Write File data into DB
        Log.info("writing to: " + targetPath);
        return writeFile(uploadedFile, targetPath, extraData);
    }

    @Override
    public ImageUploadData uploadImage(File uploadedFile, ImageUploadData extraData) {
        String targetPath = FILESTORAGE_PATH + extraData.getUploaderUserName() + "/images/"
                + extraData.getImageName() + extraData.getImageType().extension;
        Log.info("writing to: " + targetPath);
        return writeImage(uploadedFile, targetPath, extraData);
    }
    

    private FileUploadData writeFile(File uploadedFile, String path, FileUploadData extraData) {
        //creates missing dir
        try{
            String folder = path.substring(0,path.lastIndexOf('/'));
            Files.createDirectories(Paths.get(folder));
        }catch (IOException e) {
            Log.debug("Couldn't create directories for: " + path);
            return null;
        }
        boolean fileAlreadyExists = fileAlreadyExists(path);
        if (fileAlreadyExists) {
            switch (extraData.getDuplicateMethod()) {
                case DuplicateFileMethod.REPLACE -> { /* Do nothing */  }
                case DuplicateFileMethod.APPEND_NUMBER -> {
                    Log.info("changed name");
                    int lastIndxOfDirPath = path.lastIndexOf('/');
                    if(lastIndxOfDirPath < 0) 
                        lastIndxOfDirPath = path.length() - 1;
                    extraData.setFileName(getFilenameWithNumberExtension(path.substring(0,lastIndxOfDirPath) + "/", extraData.getFileName()));//TODO potential error cause
                    Log.info("new filename: " + extraData.getFileName());
                    path = path.substring(0, path.lastIndexOf('/')) + "/" + extraData.getFileName() + extraData.getFileType();
                }
                default -> { return null; }
            }
        }
        Log.info("replace done: " + path);

        try (InputStream fileIn = new FileInputStream(uploadedFile)) {
            Files.copy(fileIn, Paths.get(path), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Log.debug("Couldn't save File " + path);
            return null;
        }
        //TODO Write File data into DB 
        return extraData;
    }

    private ImageUploadData writeImage(File uploadedImage, String path, ImageUploadData extraData) {
        //creates missing dir
        try{
            String folder = path.substring(0,path.lastIndexOf('/'));
            Files.createDirectories(Paths.get(folder));
        }catch (IOException e) {
            Log.debug("Couldn't create directories for: " + path);
            return null;
        }
        boolean fileAlreadyExists = fileAlreadyExists(path);

        if (fileAlreadyExists) {
            switch (extraData.getDuplicateMethod()) {
                case DuplicateFileMethod.REPLACE -> {
                    /* Do nothing */
                }
                case DuplicateFileMethod.APPEND_NUMBER -> {
                    int lastIndxOfDirPath = path.lastIndexOf('/');
                    if(lastIndxOfDirPath < 0) 
                        lastIndxOfDirPath = path.length() - 1;
                    extraData.setImageName(getFilenameWithNumberExtension(path.substring(0, lastIndxOfDirPath) + "/", extraData.getImageName()));//TODO potential error cause
                    path = path.substring(0, path.lastIndexOf('/')) + "/" + extraData.getImageName() + extraData.getImageType().extension; 
                }
                default -> {
                    return null;
                }
            }
        }
        Log.info("replace done: " + path);

        try (InputStream fileIn = new FileInputStream(uploadedImage)) {    
            Files.copy(fileIn, Paths.get(path), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Log.debug("Couldn't save File " + path);
            return null;
        }
        //TODO Write File data into DB 
        return extraData;
    }

    private boolean fileAlreadyExists(String targetFile) {
        File potentiallyExisting = new File(targetFile);
        return potentiallyExisting.exists();
    }

    /**
     * Counts the occurrences of the fileName inside the passed directory
     * and appends a counter (with value existing number + 1) to the fileName if a file of that name already exists
     */
    private String getFilenameWithNumberExtension(String dirPath, String fileName) {
        File dir = new File(dirPath);
        File[] filesWithName = dir.listFiles((d, name) -> name.startsWith(fileName));
        return (filesWithName.length > 0) ? fileName + "_" + filesWithName.length : fileName;
    }
}
