package de.hsos.swa.filesave.download.gateway;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.download.entity.FileListEntity;
import de.hsos.swa.filesave.download.entity.FileStorageDownload;
import de.hsos.swa.filesave.download.gateway.dbAcl.DownloadFileDataRepo;
import de.hsos.swa.filesave.download.gateway.dbAcl.DownloadTagRepo;
import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/**
 * @author Jannes Schophuis
 */
@Transactional
@ApplicationScoped
public class FileRepo implements FileStorageDownload {

    @ConfigProperty(name = "filestorage.path")
    String FILESTORAGE_PATH;
    @Inject
    DownloadFileDataRepo dataRepo;
    @Inject
    DownloadTagRepo tagRepo;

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

        // folder exist and is not a file
        List<FileListEntity> fileList = new ArrayList<>();
        for (File folderFile : selectedFolder.listFiles()) {
            String filePath = cutFilePath(folderFile.getPath());

            List<String> tagList = getTagsForFile(filePath.substring(0, filePath.lastIndexOf('/')),
                    folderFile.getName());

            FileListEntity file = new FileListEntity(
                    folderFile.getName(),
                    filePath,
                    folderFile.isDirectory(),
                    tagList);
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
        Log.error(folderPath);
        File selectedFolder = new File(folderPath);
        if (!selectedFolder.exists() || !selectedFolder.isDirectory()) {
            return null;
        }

        // folder exist and is not a file
        List<FileListEntity> fileList = new ArrayList<>();
        for (File folderFile : selectedFolder.listFiles()) {
            String filePath = cutFilePath(folderFile.getPath());

            List<String> tagList = getTagsForFile(filePath.substring(0, filePath.lastIndexOf('/')),
                    folderFile.getName());
            FileListEntity file = new FileListEntity(
                    folderFile.getName(),
                    cutFilePath(folderFile.getPath(), relativeTo),
                    folderFile.isDirectory(),
                    tagList);
            fileList.add(file);
        }
        return fileList;
    }

    @Override
    public File getFile(String path, String fileName) {
        if (path.length() >= 1 && path.charAt(path.length() - 1) != '/') {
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
        if (username == null || username.isBlank())
            return;
        try {
            Files.createDirectories(Paths.get(FILESTORAGE_PATH + username + "/files"));
            Files.createDirectories(Paths.get(FILESTORAGE_PATH + username + "/gallery"));
        } catch (IOException e) {
            Log.error("Konnte Stammverzeichnisse fuer " + username + " nicht erstellen");
        }
    }

    @Override
    public List<FileListEntity> listFilesByTag(@ValidTagInputConstraint String tagName, String username) {
        Collection<TagEntity> tags = tagRepo.searchTags(tagName, Integer.MAX_VALUE);
        List<FileDataEntity> dataEntities = new ArrayList<>();
        for (TagEntity tag : tags) {
            dataEntities.addAll(dataRepo.searchByTag(tag, username));
        }
        
        List<FileListEntity> listEntities = new ArrayList<>();
        for (FileDataEntity data : dataEntities) {
            String filePath = cutFilePath(data.getFilepath());
            List<String> tagList = getTagsForFile(filePath.substring(0, filePath.lastIndexOf('/')), data.getFilename());
            
            listEntities.add(new FileListEntity(
                    data.getFilename(), data.getFilepath(), data.getFiletype() == null || data.getFiletype().isBlank(),
                    tagList));
        }
        return listEntities;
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

    private List<String> getTagsForFile(String folderPath, String fileName) {
        if(folderPath.charAt(folderPath.length()-1) != '/')
            folderPath = folderPath.concat("/");
        FileDataEntity fileData = dataRepo.getFileById(fileName, folderPath);
        List<String> tagList = new ArrayList<>();
        if (fileData != null) {
            Log.info(fileData.getTags());
            tagList = fileData.getTags().stream().map(TagEntity::getTagInhalt).toList();
        }

        Log.info("tags for: " + folderPath + fileName + "   " + tagList);
        return tagList;
    }
}
