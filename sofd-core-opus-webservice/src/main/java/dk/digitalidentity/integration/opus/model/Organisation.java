package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Organisation {

    @JacksonXmlProperty(localName = "Gyldighedsstart", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstart;

    @JacksonXmlProperty(localName = "Gyldighedsstop", namespace = "urn:oio:medarbejder:1.0.0")
    private String gyldighedsstop;

    @JacksonXmlProperty(localName = "Medarbejderkreds", namespace = "urn:oio:medarbejder:1.0.0")
    private String medarbejderkreds;

    @JacksonXmlProperty(localName = "Ansaettelsesforhold", namespace = "urn:oio:medarbejder:1.0.0")
    private String ansaettelsesforhold;

    @JacksonXmlProperty(localName = "Organisationsenhed", namespace = "urn:oio:medarbejder:1.0.0")
    private String organisationsenhed;

    @JacksonXmlProperty(localName = "OrganisationsenhedTekst", namespace = "urn:oio:medarbejder:1.0.0")
    private String organisationsenhedTekst;

    @JacksonXmlProperty(localName = "Stilling", namespace = "urn:oio:medarbejder:1.0.0")
    private String stilling;

    @JacksonXmlProperty(localName = "StillingTekst", namespace = "urn:oio:medarbejder:1.0.0")
    private String stillingTekst;

    @JacksonXmlProperty(localName = "OrganisationAdresse", namespace = "urn:oio:medarbejder:1.0.0")
    private String organisationAdresse;

    @JacksonXmlProperty(localName = "OrganisationBy", namespace = "urn:oio:medarbejder:1.0.0")
    private String organisationBy;

    @JacksonXmlProperty(localName = "OrganisationPostnr", namespace = "urn:oio:medarbejder:1.0.0")
    private String organisationPostnr;

    @JacksonXmlProperty(localName = "OrganisationTelefonnr", namespace = "urn:oio:medarbejder:1.0.0")
    private String organisationTelefonnr;

    @JacksonXmlProperty(localName = "Ledermarkering", namespace = "urn:oio:medarbejder:1.0.0")
    private String ledermarkering;

    @JacksonXmlProperty(localName = "OvenliggendeOrgEnhed", namespace = "urn:oio:medarbejder:1.0.0")
    private String ovenliggendeOrgEnhed;

    @JacksonXmlProperty(localName = "OrganisationsenhedTekstKort", namespace = "urn:oio:medarbejder:1.0.0")
    private String organisationsenhedTekstKort;

    @JacksonXmlProperty(localName = "StillingTekstKort", namespace = "urn:oio:medarbejder:1.0.0")
    private String stillingTekstKort;

    public Organisation() {}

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

    public String getMedarbejderkreds() {
        return medarbejderkreds;
    }

    public void setMedarbejderkreds(String medarbejderkreds) {
        this.medarbejderkreds = medarbejderkreds;
    }

    public String getAnsaettelsesforhold() {
        return ansaettelsesforhold;
    }

    public void setAnsaettelsesforhold(String ansaettelsesforhold) {
        this.ansaettelsesforhold = ansaettelsesforhold;
    }

    public String getOrganisationsenhed() {
        return organisationsenhed;
    }

    public void setOrganisationsenhed(String organisationsenhed) {
        this.organisationsenhed = organisationsenhed;
    }

    public String getOrganisationsenhedTekst() {
        return organisationsenhedTekst;
    }

    public void setOrganisationsenhedTekst(String organisationsenhedTekst) {
        this.organisationsenhedTekst = organisationsenhedTekst;
    }

    public String getStilling() {
        return stilling;
    }

    public void setStilling(String stilling) {
        this.stilling = stilling;
    }

    public String getStillingTekst() {
        return stillingTekst;
    }

    public void setStillingTekst(String stillingTekst) {
        this.stillingTekst = stillingTekst;
    }

    public String getOrganisationAdresse() {
        return organisationAdresse;
    }

    public void setOrganisationAdresse(String organisationAdresse) {
        this.organisationAdresse = organisationAdresse;
    }

    public String getOrganisationBy() {
        return organisationBy;
    }

    public void setOrganisationBy(String organisationBy) {
        this.organisationBy = organisationBy;
    }

    public String getOrganisationPostnr() {
        return organisationPostnr;
    }

    public void setOrganisationPostnr(String organisationPostnr) {
        this.organisationPostnr = organisationPostnr;
    }

    public String getOrganisationTelefonnr() {
        return organisationTelefonnr;
    }

    public void setOrganisationTelefonnr(String organisationTelefonnr) {
        this.organisationTelefonnr = organisationTelefonnr;
    }

    public String getLedermarkering() {
        return ledermarkering;
    }

    public void setLedermarkering(String ledermarkering) {
        this.ledermarkering = ledermarkering;
    }

    public String getOvenliggendeOrgEnhed() {
        return ovenliggendeOrgEnhed;
    }

    public void setOvenliggendeOrgEnhed(String ovenliggendeOrgEnhed) {
        this.ovenliggendeOrgEnhed = ovenliggendeOrgEnhed;
    }

    public String getOrganisationsenhedTekstKort() {
        return organisationsenhedTekstKort;
    }

    public void setOrganisationsenhedTekstKort(String organisationsenhedTekstKort) {
        this.organisationsenhedTekstKort = organisationsenhedTekstKort;
    }

    public String getStillingTekstKort() {
        return stillingTekstKort;
    }

    public void setStillingTekstKort(String stillingTekstKort) {
        this.stillingTekstKort = stillingTekstKort;
    }
}
