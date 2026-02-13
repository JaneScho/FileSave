package de.hsos.swa.filesave.bearbeiten.entity;

import java.io.Serializable;
import java.util.Objects;

import de.hsos.swa.filesave.gateway.database.TagJPAEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;
import io.smallrye.common.constraint.NotNull;

/**
 * This class defines the representation of tags within the entity layer.
 * 
 * @author Chantal Westenberg
 */
@ValidTagInputConstraint
public class TagEntity implements Serializable{

    private String tagInhalt;
    public TagEntity(@NotNull String tagInhalt){
        this.tagInhalt = tagInhalt;
    }

    public String getTagInhalt(){
        return this.tagInhalt;
    }

    public static TagEntity toEntity(TagJPAEntity jpaTag){
        return new TagEntity(jpaTag.getTagInhalt());
    }

    @Override
    public String toString(){
        StringBuilder strB = new StringBuilder();
        strB.append("Tag: ");
        strB.append(tagInhalt).append(";");
        return strB.toString();
    }

    @Override
    public int hashCode(){
       return Objects.hash(tagInhalt);
    }

    @Override
    public boolean equals(Object obj){
        if(obj == this){
            return true;
        }

        if(obj instanceof TagEntity){
            TagEntity other = (TagEntity) obj;
            return this.tagInhalt.equals(other.tagInhalt);
        }

        return false;
    }


}
