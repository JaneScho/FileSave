package de.hsos.swa.filesave.download.gateway;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import de.hsos.swa.filesave.download.entity.FileListEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import de.hsos.swa.filesave.download.entity.FileStorageDownload;

@Transactional
@ApplicationScoped
public class FileRepo implements FileStorageDownload {

    private static final String FILE_STORAGE_PATH = "src/main/resources/filestorage";

    /**
     * Lists the content of the provided Folder. Does not contain files of
     * sub-folders
     */
    @Override
    public List<FileListEntity> listFolderFiles(String path) {
        String folderPath = FILE_STORAGE_PATH + path;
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

    @Override
    public File getFile(String path, String fileName) {
        if(path.charAt(path.length()-1) != '/')
            path += "/";
        String fullPath = FILE_STORAGE_PATH + path + fileName;
        File selectedFile = new File(fullPath);
        if (!selectedFile.exists() || selectedFile.isDirectory()) {
            return null;
        }
        return selectedFile;
    }

    private String cutFilePath(String fullPath){
        String cutPattern = "filestorage\\";
        int cutIndex = fullPath.indexOf(cutPattern);
        if(cutIndex == -1 || cutIndex == fullPath.length()-1)
            return fullPath;
        String cutPath = fullPath.substring(cutIndex + cutPattern.length());
        return cutPath.replace("\\", "/");
    }
}
