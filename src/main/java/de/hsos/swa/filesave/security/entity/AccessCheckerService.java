package de.hsos.swa.filesave.security.entity;

import java.util.Optional;

import de.hsos.swa.filesave.shared.securityAdapter.AccessChecker;
import de.hsos.swa.filesave.shared.securityAdapter.SecurityData;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * This service is used to check if a user is authorized to change or access the data of a file.
 * 
 * @author Chantal Westenberg
 */
@ApplicationScoped
public class AccessCheckerService implements AccessChecker{

    private FileAccessDataRepoInterface fileAccessDataRepoInterface;

    @Inject
    public AccessCheckerService(FileAccessDataRepoInterface fileAccessDataRepoInterface){
        this.fileAccessDataRepoInterface = fileAccessDataRepoInterface;
    }

    public boolean hasAccess(SecurityData securityData){

        Optional<FileAccessDataEntity> fileAccessData = fileAccessDataRepoInterface
                                                    .getFileAccessData(securityData.filename(), securityData.filepath());

        if(fileAccessData.isPresent()){

            if(securityData.username().equals(fileAccessData.get().getOwner())
                || fileAccessData.get().getShared()){
                    return true;
            }

        }
        return false;
    }
}
