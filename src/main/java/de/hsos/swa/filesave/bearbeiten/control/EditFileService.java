package de.hsos.swa.filesave.bearbeiten.control;

import java.util.List;

import de.hsos.swa.filesave.bearbeiten.entity.EditFileDataInterface;
import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.FileStorageDelete;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

/**
 * @author Chantal Westenberg
 */
@ApplicationScoped
public class EditFileService {

    private EditFileDataInterface editFileDataInterface;
    @Inject
    private FileStorageDelete fileStorage;


    @Inject
    public EditFileService(EditFileDataInterface editFileDataInterface){
        this.editFileDataInterface = editFileDataInterface;
    }

    /**
     * This method is used to control the execution of a change to the tag list associated with a file
     * @param filename the filename including the filetype extension
     * @param filepath the relative filepath of a file including the filestorage directory
     * @param tags the full list of tags to associate with the file
     * @return the edited file data in the form of a {@Link FileDataEntity} Object
     */
    @Transactional(rollbackOn = Exception.class)
    public FileDataEntity editTags(String filename, String filepath, List<@Valid TagEntity> tags){
        return this.editFileDataInterface.editTags(filename, filepath, tags);
    }

    /**
     * This method is used to control the execution of a deletion of a file
     * @param filename the filename including the filetype extension
     * @param filepath the relative filepath of a file including the filestorage directory
     * @return the result of the deletion
     */
    @Transactional(rollbackOn = Exception.class)
    public boolean deleteFile(String filename, String filepath){
        this.editFileDataInterface.deleteFile(filename, filepath);
        return this.fileStorage.deleteFile(filename, filepath);
    }

}
