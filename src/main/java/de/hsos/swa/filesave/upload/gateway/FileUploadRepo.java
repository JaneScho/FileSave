package de.hsos.swa.filesave.upload.gateway;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import de.hsos.swa.filesave.bearbeiten.control.EditFileService;
import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.upload.entity.DuplicateFileMethod;
import de.hsos.swa.filesave.upload.entity.FileStorageUpload;
import de.hsos.swa.filesave.upload.entity.FileUploadData;
import de.hsos.swa.filesave.upload.entity.ImageUploadData;
import de.hsos.swa.filesave.upload.gateway.dbAcl.FileUploadDatabaseRepoInterface;
import de.hsos.swa.filesave.upload.gateway.dbAcl.UploadTagRepo;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
/**
 * @author Jannes Schophuis
 */
@RequestScoped
public class FileUploadRepo implements FileStorageUpload {

    @ConfigProperty(name = "filestorage.path")
    String FILESTORAGE_PATH;

    @Inject
    FileUploadDatabaseRepoInterface fileDataRepo;
    @Inject
    EditFileService fileDelete;
    @Inject
    UploadTagRepo tagRepo;

    @Override
    public FileUploadData uploadFileToUserDir(File uploadedFile, FileUploadData extraData) {
        String partialPath = extraData.getUploaderUserName() + "/files/" + extraData.getPath();
        //TODO Write File data into DB
        Log.info("writing to: " + partialPath);
        return writeFile(uploadedFile, partialPath, extraData);
    }

    @Override
    public FileUploadData uploadFileToShared(File uploadedFile, FileUploadData extraData) {
        String partialPath = "shared/" + extraData.getUploaderUserName() + "/" + extraData.getPath();
        //TODO Write File data into DB
        Log.info("writing to: " + partialPath);
        return writeFile(uploadedFile, partialPath, extraData);
    }


    @Override
    public ImageUploadData uploadImage(File uploadedFile, ImageUploadData extraData) {
        String partialPath = extraData.getUploaderUserName() + "/gallery/";
        Log.info("writing to: " + partialPath);
        return writeImage(uploadedFile, partialPath, extraData);
    }

    private FileUploadData writeFile(File uploadedFile, String partialPath, FileUploadData extraData) {
        //creates missing dir
        String fullPath = FILESTORAGE_PATH + partialPath + extraData.getFileName() + extraData.getFileType();
        try {
            String folder = fullPath.substring(0, fullPath.lastIndexOf('/'));
            Files.createDirectories(Paths.get(folder));
        } catch (IOException e) {
            Log.debug("Couldn't create directories for: " + fullPath);
            return null;
        }
        boolean fileAlreadyExists = fileAlreadyExists(fullPath);
        if (fileAlreadyExists) {
            switch (extraData.getDuplicateMethod()) {
                case DuplicateFileMethod.REPLACE -> {
                    fileDelete.deleteFile(extraData.getFileName() + extraData.getFileType(), partialPath); //delete previous file data
                    }
                case DuplicateFileMethod.APPEND_NUMBER -> {
                    Log.info("changed name");
                    int lastIndxOfDirPath = fullPath.lastIndexOf('/');
                    if (lastIndxOfDirPath < 0) {
                        lastIndxOfDirPath = fullPath.length() - 1;
                    }
                    extraData.setFileName(getFilenameWithNumberExtension(fullPath.substring(0, lastIndxOfDirPath) + "/", extraData.getFileName()));//TODO potential error cause
                    Log.info("new filename: " + extraData.getFileName());
                    fullPath = fullPath.substring(0, fullPath.lastIndexOf('/')) + "/" + extraData.getFileName() + extraData.getFileType();
                }
                default -> {
                    return null;
                }
            }
        }
        Log.info("replace done: " + fullPath);

        try (InputStream fileIn = new FileInputStream(uploadedFile)) {
            Files.copy(fileIn, Paths.get(fullPath), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Log.debug("Couldn't save File " + fullPath);
            return null;
        }
        //TODO Write File data into DB 
        Log.info("saved successfully: " + writeFileDataToDB(partialPath, extraData.getFileName(), extraData.getFileType(), extraData.getUploaderUserName(), extraData.getTags()));
        return extraData;
    }

    private ImageUploadData writeImage(File uploadedImage, String partialPath, ImageUploadData extraData) {
        String fullPath = FILESTORAGE_PATH + partialPath + extraData.getImageName() + extraData.getImageType().extension;
        //creates missing dir
        try {
            String folder = fullPath.substring(0, fullPath.lastIndexOf('/'));
            Files.createDirectories(Paths.get(folder));
        } catch (IOException e) {
            Log.debug("Couldn't create directories for: " + fullPath);
            return null;
        }
        boolean fileAlreadyExists = fileAlreadyExists(fullPath);

        if (fileAlreadyExists) {
            switch (extraData.getDuplicateMethod()) {
                case DuplicateFileMethod.REPLACE -> {
                    fileDelete.deleteFile(extraData.getImageName() + extraData.getImageType().extension, partialPath); //delete previous file
                }
                case DuplicateFileMethod.APPEND_NUMBER -> {
                    int lastIndxOfDirPath = fullPath.lastIndexOf('/');
                    if (lastIndxOfDirPath < 0) {
                        lastIndxOfDirPath = fullPath.length() - 1;
                    }
                    extraData.setImageName(getFilenameWithNumberExtension(fullPath.substring(0, lastIndxOfDirPath) + "/", extraData.getImageName()));//TODO potential error cause
                    fullPath = fullPath.substring(0, fullPath.lastIndexOf('/')) + "/" + extraData.getImageName() + extraData.getImageType().extension;
                }
                default -> {
                    return null;
                }
            }
        }
        Log.info("replace done: " + fullPath);

        try (InputStream fileIn = new FileInputStream(uploadedImage)) {
            Files.copy(fileIn, Paths.get(fullPath), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Log.debug("Couldn't save File " + fullPath);
            return null;
        }
        //TODO Write File data into DB 
        Log.info("saved successfully: " + writeFileDataToDB(partialPath, extraData.getImageName(), extraData.getImageType().extension, extraData.getUploaderUserName(), extraData.getTags()));
        return extraData;
    }

    private boolean fileAlreadyExists(String targetFile) {
        File potentiallyExisting = new File(targetFile);
        return potentiallyExisting.exists();
    }

    /**
     * Counts the occurrences of the fileName inside the passed directory and
     * appends a counter (with value existing number + 1) to the fileName if a
     * file of that name already exists
     */
    private String getFilenameWithNumberExtension(String dirPath, String fileName) {
        File dir = new File(dirPath);
        File[] filesWithName = dir.listFiles((d, name) -> name.startsWith(fileName));
        return (filesWithName.length > 0) ? fileName + "_" + filesWithName.length : fileName;
    }

    @Transactional(rollbackOn = Exception.class)
    public boolean writeFileDataToDB(String path, String filename, String filetype, String uploader, List<String> tags) {
        List<TagEntity> tagEntities = new ArrayList<>();
        for(String tag: tags){
            TagEntity entity;
            try{
                entity = tagRepo.getTagById(tag);
            }
            catch(NullPointerException e){
                
                Log.info("Creating tag: " + tag + "cause error: " + e);
                entity = tagRepo.createTagInUpload(tag);
            }
            tagEntities.add(entity);
        }
        FileDataEntity fileEntity = new FileDataEntity();
        fileEntity.setFilename(filename + filetype);
        fileEntity.setFilepath(path);
        fileEntity.setFiletype(filetype);
        fileEntity.setOwner(uploader);
        fileEntity.setShared(path.startsWith("shared/"));
        fileEntity.setTags(tagEntities);
        Log.info("image saved as: " + fileEntity.getFilename() + " at " + fileEntity.getFilepath() 
            + "with tags " + tagEntities );
            fileDataRepo.deleteFile(filename, path); //clear old file data
        return fileDataRepo.addFile(fileEntity, uploader) != null;
    }
}
