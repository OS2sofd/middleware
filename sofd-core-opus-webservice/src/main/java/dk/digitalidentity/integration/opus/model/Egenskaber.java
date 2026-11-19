package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Egenskaber {

    @JacksonXmlProperty(localName = "Aktiviteter", namespace = "urn:oio:medarbejder:1.0.0")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<Aktiviteter> aktiviteter;

    @JacksonXmlProperty(localName = "Organisation", namespace = "urn:oio:medarbejder:1.0.0")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<Organisation> organisation;

    @JacksonXmlProperty(localName = "Persondata", namespace = "urn:oio:medarbejder:1.0.0")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<Persondata> persondata;

    @JacksonXmlProperty(localName = "Adresse", namespace = "urn:oio:medarbejder:1.0.0")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<Adresse> adresse;

    @JacksonXmlProperty(localName = "Arbejdstid", namespace = "urn:oio:medarbejder:1.0.0")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<Arbejdstid> arbejdstid;

    @JacksonXmlProperty(localName = "Loenindplacering", namespace = "urn:oio:medarbejder:1.0.0")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<Loenindplacering> loenindplacering;

    @JacksonXmlProperty(localName = "Kommunikation", namespace = "urn:oio:medarbejder:1.0.0")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<Kommunikation> kommunikation;

    public Egenskaber() {}

    public List<Aktiviteter> getAktiviteter() {
        return aktiviteter;
    }

    public void setAktiviteter(List<Aktiviteter> aktiviteter) {
        this.aktiviteter = aktiviteter;
    }

    public List<Organisation> getOrganisation() {
        return organisation;
    }

    public void setOrganisation(List<Organisation> organisation) {
        this.organisation = organisation;
    }

    public List<Persondata> getPersondata() {
        return persondata;
    }

    public void setPersondata(List<Persondata> persondata) {
        this.persondata = persondata;
    }

    public List<Adresse> getAdresse() {
        return adresse;
    }

    public void setAdresse(List<Adresse> adresse) {
        this.adresse = adresse;
    }

    public List<Arbejdstid> getArbejdstid() {
        return arbejdstid;
    }

    public void setArbejdstid(List<Arbejdstid> arbejdstid) {
        this.arbejdstid = arbejdstid;
    }

    public List<Loenindplacering> getLoenindplacering() {
        return loenindplacering;
    }

    public void setLoenindplacering(List<Loenindplacering> loenindplacering) {
        this.loenindplacering = loenindplacering;
    }

    public List<Kommunikation> getKommunikation() {
        return kommunikation;
    }

    public void setKommunikation(List<Kommunikation> kommunikation) {
        this.kommunikation = kommunikation;
    }
}
