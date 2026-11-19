package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Adresse {

    @JacksonXmlProperty(localName = "Gyldighedsstart", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstart;

    @JacksonXmlProperty(localName = "Gyldighedsstop", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstop;

    @JacksonXmlProperty(localName = "Adresseart", namespace = "urn:oio:medarbejder:1.0.0")
    private String adresseart;

    @JacksonXmlProperty(localName = "GadeVejNr", namespace = "urn:oio:medarbejder:1.0.0")
    private String gadeVejNr;

    @JacksonXmlProperty(localName = "Postnummer", namespace = "urn:oio:medarbejder:1.0.0")
    private String postnummer;

    @JacksonXmlProperty(localName = "By", namespace = "urn:oio:medarbejder:1.0.0")
    private String by;

    @JacksonXmlProperty(localName = "Land", namespace = "urn:oio:medarbejder:1.0.0")
    private String land;

    public Adresse() {}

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

    public String getAdresseart() {
        return adresseart;
    }

    public void setAdresseart(String adresseart) {
        this.adresseart = adresseart;
    }

    public String getGadeVejNr() {
        return gadeVejNr;
    }

    public void setGadeVejNr(String gadeVejNr) {
        this.gadeVejNr = gadeVejNr;
    }

    public String getPostnummer() {
        return postnummer;
    }

    public void setPostnummer(String postnummer) {
        this.postnummer = postnummer;
    }

    public String getBy() {
        return by;
    }

    public void setBy(String by) {
        this.by = by;
    }

    public String getLand() {
        return land;
    }

    public void setLand(String land) {
        this.land = land;
    }

    public String getFormattedAddress() {
        return String.format("%s, %s %s, %s",
            gadeVejNr != null ? gadeVejNr : "",
            postnummer != null ? postnummer : "",
            by != null ? by : "",
            land != null ? land : "");
    }
}
