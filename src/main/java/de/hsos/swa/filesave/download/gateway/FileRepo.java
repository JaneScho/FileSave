package de.hsos.swa.filesave.download.gateway;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import de.hsos.swa.filesave.download.entity.FileListEntity;
import de.hsos.swa.filesave.download.entity.FileStorageDownload;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@Transactional
@ApplicationScoped
public class FileRepo implements FileStorageDownload {

    @ConfigProperty(name = "filestorage.path")
    String FILESTORAGE_PATH;

    /**
     * Lists the content of the provided Folder. Does not contain files of
     * sub-folders
     */
    @Override
    public List<FileListEntity> listFolderFiles(String path) {
        String folderPath = FILESTORAGE_PATH + path;
        Log.info(folderPath);
        File selectedFolder = new File(folderPath);
        if (!selectedFolder.exists() || !selectedFolder.isDirectory()) {
            return null;
        }

        //folder exist and is not a file
        List<FileListEntity> fileList = new ArrayList<>();
        for (File folderFile : selectedFolder.listFiles()) {
            FileListEntity file = new FileListEntity(
                    folderFile.getName(),
                    cutFilePath(folderFile.getPath()),
                    folderFile.isDirectory());
            fileList.add(file);
        }
        return fileList;
    }

    /**
     * Lists the content of the provided Folder. Does not contain files of
     * sub-folders
     */
    @Override
    public List<FileListEntity> listFolderFiles(String path, String relativeTo) {
        String folderPath = FILESTORAGE_PATH + relativeTo + path;
        Log.info(folderPath);
        File selectedFolder = new File(folderPath);
        if (!selectedFolder.exists() || !selectedFolder.isDirectory()) {
            return null;
        }

        //folder exist and is not a file
        List<FileListEntity> fileList = new ArrayList<>();
        for (File folderFile : selectedFolder.listFiles()) {
            FileListEntity file = new FileListEntity(
                    folderFile.getName(),
                    cutFilePath(folderFile.getPath(), relativeTo),
                    folderFile.isDirectory());
            fileList.add(file);
        }
        return fileList;
    }

    @Override
    public File getFile(String path, String fileName) {
        if (path.charAt(path.length() - 1) != '/') {
            path += "/";
        }
        String fullPath = FILESTORAGE_PATH + path + fileName;
        Log.info("getting file: " + fullPath);
        File selectedFile = new File(fullPath);
        if (!selectedFile.exists() || selectedFile.isDirectory()) {
            return null;
        }
        return selectedFile;
    }

    @Override
    public void createRootDir(String username) {
        try {
            Files.createDirectories(Paths.get(FILESTORAGE_PATH + username + "/files"));
            Files.createDirectories(Paths.get(FILESTORAGE_PATH + username + "/gallery"));
        }catch(IOException e){
            Log.error("Konnte Stammverzeichnisse fuer " + username + " nicht erstellen");
        }

    }

    private String cutFilePath(String fullPath) {
        String cutPattern = "filestorage\\";
        int cutIndex = fullPath.indexOf(cutPattern);
        if (cutIndex == -1 || cutIndex == fullPath.length() - 1) {
            return fullPath;
        }
        String cutPath = fullPath.substring(cutIndex + cutPattern.length());
        return cutPath.replace("\\", "/");
    }

    private String cutFilePath(String fullPath, String cutPattern) {
        cutPattern = "filestorage/" + cutPattern;
        fullPath = fullPath.replace("\\", "/");
        int cutIndex = fullPath.indexOf(cutPattern);
        if (cutIndex == -1 || cutIndex == fullPath.length() - 1) {
            return fullPath;
        }
        String cutPath = fullPath.substring(cutIndex + cutPattern.length());
        return cutPath.replace("\\", "/");
    }
}
