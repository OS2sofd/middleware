package dk.digitalidentity.integration.opus.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JacksonXmlRootElement(localName = "ListInput", namespace = "urn:oio:medarbejder:1.0.0")
public class ListInput {

    @JacksonXmlProperty(localName = "ModtagerRef", namespace = "urn:oio:sagdok:3.0.0")
    private Identifikator modtagerRef;

    @JacksonXmlProperty(localName = "MedarbejderRef", namespace = "urn:oio:sagdok:3.0.0")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<Identifikator> medarbejderRef;

    @JacksonXmlProperty(localName = "RegistreringFraFilter", namespace = "urn:oio:sagdok:3.0.0")
    private RegistreringFraFilter registreringFraFilter;

    @JacksonXmlProperty(localName = "VirkningFraFilter", namespace = "urn:oio:sagdok:3.0.0")
    private VirkningFraFilter virkningFraFilter;

    @JacksonXmlProperty(localName = "Datakategori", namespace = "urn:oio:medarbejder:1.0.0")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<String> datakategorier;

    public ListInput() {}

    public ListInput(Identifikator modtagerRef, List<Identifikator> medarbejderRef, RegistreringFraFilter registreringFraFilter, VirkningFraFilter virkningFraFilter, List<String> datakategorier) {
        this.modtagerRef = modtagerRef;
        this.medarbejderRef = medarbejderRef;
        this.datakategorier = datakategorier;

        if (registreringFraFilter != null) {
        	this.registreringFraFilter = registreringFraFilter;
        }
        
        if (virkningFraFilter != null) {
        	this.virkningFraFilter = virkningFraFilter;
        }
    }

    public Identifikator getModtagerRef() {
        return modtagerRef;
    }

    public void setModtagerRef(Identifikator modtagerRef) {
        this.modtagerRef = modtagerRef;
    }

    public List<Identifikator> getMedarbejderRef() {
        return medarbejderRef;
    }

    public void setMedarbejderRef(List<Identifikator> medarbejderRef) {
        this.medarbejderRef = medarbejderRef;
    }

    public RegistreringFraFilter getRegistreringFraFilter() {
        return registreringFraFilter;
    }

    public void setRegistreringFraFilter(RegistreringFraFilter registreringFraFilter) {
        this.registreringFraFilter = registreringFraFilter;
    }

    public List<String> getDatakategorier() {
        return datakategorier;
    }

    public void setDatakategorier(List<String> datakategorier) {
        this.datakategorier = datakategorier;
    }
}
