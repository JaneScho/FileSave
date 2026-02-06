package de.hsos.swa.filesave.upload.gateway;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import de.hsos.swa.filesave.upload.entity.DuplicateFileMethod;
import de.hsos.swa.filesave.upload.entity.FileStorageUpload;
import de.hsos.swa.filesave.upload.entity.FileUploadData;
import de.hsos.swa.filesave.upload.entity.ImageUploadData;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.RequestScoped;

@RequestScoped
public class FileUploadRepo implements FileStorageUpload {

    private static final String FILESTORAGE_PATH = "src/main/resources/filestorage";
    
    
    @Override
    public FileUploadData uploadFileToUserDir(File uploadedFile, FileUploadData extraData) {
        String targetPath = FILESTORAGE_PATH + "/" + extraData.getUploaderUserName() + "/" 
                                + extraData.getPath() + extraData.getFileName() + extraData.getFileType();
        boolean fileAlreadyExists = fileAlreadyExists(targetPath);

        if (fileAlreadyExists) {
            switch (extraData.getDuplicateMethod()) {
                case DuplicateFileMethod.REPLACE -> { /* Do nothing */}
                case DuplicateFileMethod.APPEND_NUMBER -> { 
                    extraData.setFileName(getFileWithNumberExtension(extraData.getPath(), extraData.getFileName()));
                    targetPath = FILESTORAGE_PATH + extraData.getPath() + extraData.getFileName() + extraData.getFileType(); 
                }
                default -> { return null; }
            }
        }

        try (InputStream fileIn = new FileInputStream(uploadedFile)) {
            Files.copy(fileIn, Paths.get(targetPath), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Log.debug("Couldn't save File " + targetPath);
            return null;
        }
        return extraData;
    }


    @Override
    public FileUploadData uploadFileToShared(File uploadedFile, FileUploadData extraData) {
        throw new UnsupportedOperationException("Not supported yet.");
    }


    @Override
    public ImageUploadData uploadImage(File uploadedFile, ImageUploadData extraData) {
        throw new UnsupportedOperationException("Not supported yet.");
    }


    private boolean fileAlreadyExists(String targetFile) {
        File potentiallyExisting = new File(targetFile);
        return potentiallyExisting.exists();
    }

    private String getFileWithNumberExtension(String dirPath, String fileName){
        File dir = new File(FILESTORAGE_PATH + dirPath);
        File[] filesWithName = dir.listFiles((d, name) -> name.startsWith(fileName));
        
        //calculate the number to append to the name
        int maxNbr = 0;
        for(File f: filesWithName){
            int extensionDot = f.getName().lastIndexOf('.');
            String baseName = f.getName().substring(0,extensionDot);
            int numberSeperator = baseName.lastIndexOf('_');
            if(numberSeperator != -1){
                String fileNumberExtension = baseName.substring(numberSeperator);
                int fileNumber = -1;
                try {
                    fileNumber = Integer.parseInt(fileNumberExtension);    
                } catch (NumberFormatException e) {}
                if(fileNumber > maxNbr)
                    maxNbr = fileNumber;
            }
        }
        //append number or return normal name
        if(maxNbr > 0)
            return fileName + "_" + maxNbr;
        return fileName;
    }
}
