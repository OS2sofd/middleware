package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StandardRetur {

    @JacksonXmlProperty(localName = "StatusKode", namespace = "urn:oio:sagdok:3.0.0")
    private String statusKode;

    @JacksonXmlProperty(localName = "FejlbeskedTekst", namespace = "urn:oio:sagdok:3.0.0")
    private String fejlbeskedTekst;

    public StandardRetur() {}

    public String getStatusKode() {
        return statusKode;
    }

    public void setStatusKode(String statusKode) {
        this.statusKode = statusKode;
    }

    public String getFejlbeskedTekst() {
        return fejlbeskedTekst;
    }

    public void setFejlbeskedTekst(String fejlbeskedTekst) {
        this.fejlbeskedTekst = fejlbeskedTekst;
    }

    public boolean isSuccess() {
        return "0".equals(statusKode);
    }
}
