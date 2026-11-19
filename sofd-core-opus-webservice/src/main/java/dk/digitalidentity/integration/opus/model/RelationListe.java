package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RelationListe {

    @JacksonXmlProperty(localName = "Personaleleder", namespace = "urn:oio:medarbejder:1.0.0")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<Personaleleder> personaleleder;

    public RelationListe() {}

    public List<Personaleleder> getPersonaleleder() {
        return personaleleder;
    }

    public void setPersonaleleder(List<Personaleleder> personaleleder) {
        this.personaleleder = personaleleder;
    }
}
