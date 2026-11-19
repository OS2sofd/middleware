package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Persondata {

    @JacksonXmlProperty(localName = "Gyldighedsstart", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstart;

    @JacksonXmlProperty(localName = "Gyldighedsstop", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstop;

    @JacksonXmlProperty(localName = "CPR-nummer", namespace = "urn:oio:medarbejder:1.0.0")
    private String cprNummer;

    @JacksonXmlProperty(localName = "Efternavn", namespace = "urn:oio:medarbejder:1.0.0")
    private String efternavn;

    @JacksonXmlProperty(localName = "Fornavn", namespace = "urn:oio:medarbejder:1.0.0")
    private String fornavn;

    @JacksonXmlProperty(localName = "PersonaleIdentifikator", namespace = "urn:oio:medarbejder:1.0.0")
    private String personaleIdentifikator;

    public Persondata() {}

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

    public String getCprNummer() {
        return cprNummer;
    }

    public void setCprNummer(String cprNummer) {
        this.cprNummer = cprNummer;
    }

    public String getEfternavn() {
        return efternavn;
    }

    public void setEfternavn(String efternavn) {
        this.efternavn = efternavn;
    }

    public String getFornavn() {
        return fornavn;
    }

    public void setFornavn(String fornavn) {
        this.fornavn = fornavn;
    }

    public String getPersonaleIdentifikator() {
        return personaleIdentifikator;
    }

    public void setPersonaleIdentifikator(String personaleIdentifikator) {
        this.personaleIdentifikator = personaleIdentifikator;
    }

    public String getFullName() {
        return (fornavn != null ? fornavn : "") + " " + (efternavn != null ? efternavn : "").trim();
    }
}
