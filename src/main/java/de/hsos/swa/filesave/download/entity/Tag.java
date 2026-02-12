package de.hsos.swa.filesave.download.entity;


//TODO: wird diese Klasse ueberhaupt benutzt?
public class Tag {
    String tagName = "unbekannt";
    
    public Tag(String tagName) {
        this.tagName = tagName;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    
}
