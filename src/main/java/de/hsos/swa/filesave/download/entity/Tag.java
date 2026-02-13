package de.hsos.swa.filesave.download.entity;


/**
 * @author Jannes Schophuis
 * Defined as an entity, to possibly extend with a Tag color later
 */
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

    @Override
    public String toString() {
        return tagName;
    }
}
