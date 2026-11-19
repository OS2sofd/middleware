package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Arbejdstid {

    @JacksonXmlProperty(localName = "Gyldighedsstart", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstart;

    @JacksonXmlProperty(localName = "Gyldighedsstop", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstop;

    @JacksonXmlProperty(localName = "ArbejdstimerAar", namespace = "urn:oio:medarbejder:1.0.0")
    private String arbejdstimerAar;

    @JacksonXmlProperty(localName = "TimetalTaeller", namespace = "urn:oio:medarbejder:1.0.0")
    private String timetalTaeller;

    @JacksonXmlProperty(localName = "TimetalNaevner", namespace = "urn:oio:medarbejder:1.0.0")
    private String timetalNaevner;

    @JacksonXmlProperty(localName = "TimetalTaellerTid", namespace = "urn:oio:medarbejder:1.0.0")
    private String timetalTaellerTid;

    @JacksonXmlProperty(localName = "TimetalNaevnerTid", namespace = "urn:oio:medarbejder:1.0.0")
    private String timetalNaevnerTid;

    @JacksonXmlProperty(localName = "Arbejdstidstype", namespace = "urn:oio:medarbejder:1.0.0")
    private String arbejdstidstype;

    @JacksonXmlProperty(localName = "TimetalAnsaettelse", namespace = "urn:oio:medarbejder:1.0.0")
    private String timetalAnsaettelse;

    @JacksonXmlProperty(localName = "TimetalFratraedelse", namespace = "urn:oio:medarbejder:1.0.0")
    private String timetalFratraedelse;

    public Arbejdstid() {}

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

    public String getArbejdstimerAar() {
        return arbejdstimerAar;
    }

    public void setArbejdstimerAar(String arbejdstimerAar) {
        this.arbejdstimerAar = arbejdstimerAar;
    }

    public String getTimetalTaeller() {
        return timetalTaeller;
    }

    public void setTimetalTaeller(String timetalTaeller) {
        this.timetalTaeller = timetalTaeller;
    }

    public String getTimetalNaevner() {
        return timetalNaevner;
    }

    public void setTimetalNaevner(String timetalNaevner) {
        this.timetalNaevner = timetalNaevner;
    }

    public String getTimetalTaellerTid() {
        return timetalTaellerTid;
    }

    public void setTimetalTaellerTid(String timetalTaellerTid) {
        this.timetalTaellerTid = timetalTaellerTid;
    }

    public String getTimetalNaevnerTid() {
        return timetalNaevnerTid;
    }

    public void setTimetalNaevnerTid(String timetalNaevnerTid) {
        this.timetalNaevnerTid = timetalNaevnerTid;
    }

    public String getArbejdstidstype() {
        return arbejdstidstype;
    }

    public void setArbejdstidstype(String arbejdstidstype) {
        this.arbejdstidstype = arbejdstidstype;
    }

    public String getTimetalAnsaettelse() {
        return timetalAnsaettelse;
    }

    public void setTimetalAnsaettelse(String timetalAnsaettelse) {
        this.timetalAnsaettelse = timetalAnsaettelse;
    }

    public String getTimetalFratraedelse() {
        return timetalFratraedelse;
    }

    public void setTimetalFratraedelse(String timetalFratraedelse) {
        this.timetalFratraedelse = timetalFratraedelse;
    }
}
