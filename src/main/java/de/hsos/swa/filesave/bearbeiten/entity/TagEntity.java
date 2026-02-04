package de.hsos.swa.filesave.bearbeiten.entity;

import java.io.Serializable;

import de.hsos.swa.filesave.gateway.TagJPAEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;
import io.smallrye.common.constraint.NotNull;
import jakarta.persistence.Column;

/**
 * @author Chantal Westenberg
 */
@ValidTagInputConstraint
public class TagEntity implements Serializable{
    @Column(name = "tagInhalt", unique = true, nullable = false)
    private String tagInhalt;
    private long id;

    public TagEntity(@NotNull Long id, @NotNull String tagInhalt){
        this.id = id;
        this.tagInhalt = tagInhalt;
    }

    public long getId(){
        return this.id;
    }

    public String getTagInhalt(){
        return this.tagInhalt;
    }

    public static TagEntity toEntity(TagJPAEntity jpaTag){
        return new TagEntity(jpaTag.getId(), jpaTag.getTagInhalt());
    }

    @Override
    public String toString(){
        StringBuilder strB = new StringBuilder();
        strB.append("Tag: ");
        strB.append(id).append(", ");
        strB.append(tagInhalt).append(";");
        return strB.toString();
    }

    @Override
    public int hashCode(){
        return (int)id;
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
