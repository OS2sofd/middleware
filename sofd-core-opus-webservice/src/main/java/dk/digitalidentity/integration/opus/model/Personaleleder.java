package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Personaleleder {

    @JacksonXmlProperty(localName = "MedarbejderRef", namespace = "urn:oio:sagdok:3.0.0")
    private Identifikator medarbejderRef;

    @JacksonXmlProperty(localName = "Gyldighedsstart", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstart;

    @JacksonXmlProperty(localName = "FornavnOverordnet", namespace = "urn:oio:medarbejder:1.0.0")
    private String fornavnOverordnet;

    @JacksonXmlProperty(localName = "EfternavnOverordnet", namespace = "urn:oio:medarbejder:1.0.0")
    private String efternavnOverordnet;

    @JacksonXmlProperty(localName = "SammensatNavnOverordnet", namespace = "urn:oio:medarbejder:1.0.0")
    private String sammensatNavnOverordnet;

    public Personaleleder() {}

    public Identifikator getMedarbejderRef() {
        return medarbejderRef;
    }

    public void setMedarbejderRef(Identifikator medarbejderRef) {
        this.medarbejderRef = medarbejderRef;
    }

    public String getGyldighedsstart() {
        return gyldighedsstart;
    }

    public void setGyldighedsstart(String gyldighedsstart) {
        this.gyldighedsstart = gyldighedsstart;
    }

    public String getFornavnOverordnet() {
        return fornavnOverordnet;
    }

    public void setFornavnOverordnet(String fornavnOverordnet) {
        this.fornavnOverordnet = fornavnOverordnet;
    }

    public String getEfternavnOverordnet() {
        return efternavnOverordnet;
    }

    public void setEfternavnOverordnet(String efternavnOverordnet) {
        this.efternavnOverordnet = efternavnOverordnet;
    }

    public String getSammensatNavnOverordnet() {
        return sammensatNavnOverordnet;
    }

    public void setSammensatNavnOverordnet(String sammensatNavnOverordnet) {
        this.sammensatNavnOverordnet = sammensatNavnOverordnet;
    }
}
