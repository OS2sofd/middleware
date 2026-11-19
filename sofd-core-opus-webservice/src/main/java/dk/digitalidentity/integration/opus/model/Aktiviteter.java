package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Aktiviteter {

    @JacksonXmlProperty(localName = "Gyldighedsstart", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstart;

    @JacksonXmlProperty(localName = "Gyldighedsstop", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstop;

    @JacksonXmlProperty(localName = "Aktivitetsart", namespace = "urn:oio:medarbejder:1.0.0")
    private String aktivitetsart;

    @JacksonXmlProperty(localName = "AktivitetsAarsag", namespace = "urn:oio:medarbejder:1.0.0")
    private String aktivitetsAarsag;

    @JacksonXmlProperty(localName = "StatusBeskaeftigelse", namespace = "urn:oio:medarbejder:1.0.0")
    private String statusBeskaeftigelse;

    @JacksonXmlProperty(localName = "Ansaettelsesdato", namespace = "urn:oio:medarbejder:1.0.0")
    private String ansaettelsesdato;

    @JacksonXmlProperty(localName = "Fratraedelsesdato", namespace = "urn:oio:medarbejder:1.0.0")
    private String fratraedelsesdato;

    public Aktiviteter() {}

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

    public String getAktivitetsart() {
        return aktivitetsart;
    }

    public void setAktivitetsart(String aktivitetsart) {
        this.aktivitetsart = aktivitetsart;
    }

    public String getAktivitetsAarsag() {
        return aktivitetsAarsag;
    }

    public void setAktivitetsAarsag(String aktivitetsAarsag) {
        this.aktivitetsAarsag = aktivitetsAarsag;
    }

    public String getStatusBeskaeftigelse() {
        return statusBeskaeftigelse;
    }

    public void setStatusBeskaeftigelse(String statusBeskaeftigelse) {
        this.statusBeskaeftigelse = statusBeskaeftigelse;
    }

    public String getAnsaettelsesdato() {
        return ansaettelsesdato;
    }

    public void setAnsaettelsesdato(String ansaettelsesdato) {
        this.ansaettelsesdato = ansaettelsesdato;
    }

    public String getFratraedelsesdato() {
        return fratraedelsesdato;
    }

    public void setFratraedelsesdato(String fratraedelsesdato) {
        this.fratraedelsesdato = fratraedelsesdato;
    }
}
