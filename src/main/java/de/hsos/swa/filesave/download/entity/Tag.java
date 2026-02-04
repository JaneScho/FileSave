package de.hsos.swa.filesave.download.entity;

public class Tag {
    Long id = -1l;
    String tagName = "unbekannt";
    
    public Tag(Long id, String tagName) {
        this.id = id;
        this.tagName = tagName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    
}
