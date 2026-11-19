package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Kommunikation {

    @JacksonXmlProperty(localName = "Gyldighedsstart", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstart;

    @JacksonXmlProperty(localName = "Gyldighedsstop", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstop;

    @JacksonXmlProperty(localName = "Sekvensnummer", namespace = "urn:oio:medarbejder:1.0.0")
    private String sekvensnummer;

    @JacksonXmlProperty(localName = "Kommunikationsart", namespace = "urn:oio:medarbejder:1.0.0")
    private String kommunikationsart;

    @JacksonXmlProperty(localName = "KommunikationsID", namespace = "urn:oio:medarbejder:1.0.0")
    private String kommunikationsID;

    public Kommunikation() {}

    public String getGyldighedsstart() {
        return gyldighedsstart;
    }

    public void setGyldighedsstart(String gyldighedsstart) {
        this.gyldighedsstart = gyldighedsstart;
    }

    public String getGyldighedsstop() {
        return gyldighedsstop;
    }

    public void setGyldighedsstop(String gyldighedsstop) {
        this.gyldighedsstop = gyldighedsstop;
    }

    public String getSekvensnummer() {
        return sekvensnummer;
    }

    public void setSekvensnummer(String sekvensnummer) {
        this.sekvensnummer = sekvensnummer;
    }

    public String getKommunikationsart() {
        return kommunikationsart;
    }

    public void setKommunikationsart(String kommunikationsart) {
        this.kommunikationsart = kommunikationsart;
    }

    public String getKommunikationsID() {
        return kommunikationsID;
    }

    public void setKommunikationsID(String kommunikationsID) {
        this.kommunikationsID = kommunikationsID;
    }
}
