package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LaesResultat {

    @JacksonXmlProperty(localName = "MedarbejderRef", namespace = "urn:oio:sagdok:3.0.0")
    private Identifikator medarbejderRef;

    @JacksonXmlProperty(localName = "Registrering", namespace = "urn:oio:medarbejder:1.0.0")
    private Registrering registrering;

    public LaesResultat() {}

    public Identifikator getMedarbejderRef() {
        return medarbejderRef;
    }

    public void setMedarbejderRef(Identifikator medarbejderRef) {
        this.medarbejderRef = medarbejderRef;
    }

    public Registrering getRegistrering() {
        return registrering;
    }

    public void setRegistrering(Registrering registrering) {
        this.registrering = registrering;
    }
}
