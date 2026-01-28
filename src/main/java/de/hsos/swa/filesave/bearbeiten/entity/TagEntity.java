package de.hsos.swa.filesave.bearbeiten.entity;

import java.io.Serializable;

import de.hsos.swa.filesave.gateway.TagJPAEntity;
import io.smallrye.common.constraint.NotNull;

public class TagEntity implements Serializable{
    private String tagInhalt;
    private Long id;

    public TagEntity(@NotNull Long id, @NotNull String tagInhalt){
        this.id = id;
        this.tagInhalt = tagInhalt;
    }

    public Long getId(){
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

}
