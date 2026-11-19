package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Identifikator {

    @JacksonXmlProperty(localName = "UUIDIdentifikator", namespace = "urn:oio:sagdok:3.0.0")
    private String uuidIdentifikator;

    @JacksonXmlProperty(localName = "URNIdentifikator", namespace = "urn:oio:sagdok:3.0.0")
    private String urnIdentifikator;

    public Identifikator() {}

    public Identifikator(String urnIdentifikator) {
        this.uuidIdentifikator = "NOTUSED";
        this.urnIdentifikator = urnIdentifikator;
    }

    public String getUuidIdentifikator() {
        return uuidIdentifikator;
    }

    public void setUuidIdentifikator(String uuidIdentifikator) {
        this.uuidIdentifikator = uuidIdentifikator;
    }

    public String getUrnIdentifikator() {
        return urnIdentifikator;
    }

    public void setUrnIdentifikator(String urnIdentifikator) {
        this.urnIdentifikator = urnIdentifikator;
    }
}
