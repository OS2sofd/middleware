package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Loenindplacering {

    @JacksonXmlProperty(localName = "Gyldighedsstart", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstart;

    @JacksonXmlProperty(localName = "Gyldighedsstop", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstop;

    @JacksonXmlProperty(localName = "DecentralAnsaettelse", namespace = "urn:oio:medarbejder:1.0.0")
    private boolean decentralAnsaettelse;

    @JacksonXmlProperty(localName = "Loenklassenummer", namespace = "urn:oio:medarbejder:1.0.0")
    private String loenklassenummer;

    @JacksonXmlProperty(localName = "Erfaringsdato", namespace = "urn:oio:medarbejder:1.0.0")
    private String erfaringsdato;

    public Loenindplacering() {}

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

    public boolean isDecentralAnsaettelse() {
        return decentralAnsaettelse;
    }

    public void setDecentralAnsaettelse(boolean decentralAnsaettelse) {
        this.decentralAnsaettelse = decentralAnsaettelse;
    }

    public String getLoenklassenummer() {
        return loenklassenummer;
    }

    public void setLoenklassenummer(String loenklassenummer) {
        this.loenklassenummer = loenklassenummer;
    }

    public String getErfaringsdato() {
        return erfaringsdato;
    }

    public void setErfaringsdato(String erfaringsdato) {
        this.erfaringsdato = erfaringsdato;
    }
}
