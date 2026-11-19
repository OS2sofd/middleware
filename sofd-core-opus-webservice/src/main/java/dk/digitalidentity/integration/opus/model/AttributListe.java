package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AttributListe {

    @JacksonXmlProperty(localName = "Egenskaber", namespace = "urn:oio:medarbejder:1.0.0")
    private Egenskaber egenskaber;

    public AttributListe() {}

    public Egenskaber getEgenskaber() {
        return egenskaber;
    }

    public void setEgenskaber(Egenskaber egenskaber) {
        this.egenskaber = egenskaber;
    }
}
