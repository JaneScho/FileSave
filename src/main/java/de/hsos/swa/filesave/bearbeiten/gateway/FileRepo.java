package de.hsos.swa.filesave.bearbeiten.gateway;

import java.io.File;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import de.hsos.swa.filesave.bearbeiten.entity.FileStorageDelete;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.RequestScoped;

/**
 * @author Jannes Schophuis
 */
@RequestScoped
public class FileRepo implements FileStorageDelete {

    @ConfigProperty(name = "filestorage.path")
    String FILESTORAGE_PATH;

    @Override
    public boolean deleteFile(String filename, String partialPath) {
        String fullPath = FILESTORAGE_PATH + partialPath + filename;
        File potentiallyExisting = new File(fullPath);

        if (potentiallyExisting.exists()) {
            File parentFolder = new File(potentiallyExisting.getParent());
            boolean deletedFile = potentiallyExisting.delete();
            if(parentFolder.exists() && parentFolder.isDirectory() && parentFolder.listFiles().length <= 0)
                Log.info("Deleted folder: " + parentFolder.delete());
            return deletedFile;
        }

        return false;
    }

}
