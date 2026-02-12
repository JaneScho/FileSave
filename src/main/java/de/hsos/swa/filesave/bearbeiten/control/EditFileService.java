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

    @Transactional(rollbackOn = Exception.class)
    public FileDataEntity editTags(String filename, String filepath, List<@Valid TagEntity> tags){
        return this.editFileDataInterface.editTags(filename, filepath, tags);
    }

    @Transactional(rollbackOn = Exception.class)
    public boolean deleteFile(String filename, String filepath){

        //TODO: an dieser Stelle wäre ein try catch block wahrscheinlich sehr nützlich
        //-> damit File Service und DB übereinstimmen, falls etwas schief geht
        this.editFileDataInterface.deleteFile(filename, filepath);
        return this.fileStorage.deleteFile(filename, filepath);
    }

}
