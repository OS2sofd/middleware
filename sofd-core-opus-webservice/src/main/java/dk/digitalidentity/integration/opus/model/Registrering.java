package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Registrering {

    @JacksonXmlProperty(localName = "AttributListe", namespace = "urn:oio:medarbejder:1.0.0")
    private AttributListe attributListe;

    @JacksonXmlProperty(localName = "RelationListe", namespace = "urn:oio:medarbejder:1.0.0")
    private RelationListe relationListe;

    public Registrering() {}

    public AttributListe getAttributListe() {
        return attributListe;
    }

    public void setAttributListe(AttributListe attributListe) {
        this.attributListe = attributListe;
    }

    public RelationListe getRelationListe() {
        return relationListe;
    }

    public void setRelationListe(RelationListe relationListe) {
        this.relationListe = relationListe;
    }
}
