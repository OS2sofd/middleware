package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JacksonXmlRootElement(localName = "ListOutput", namespace = "urn:oio:medarbejder:1.0.0")
public class ListOutput {

    @JacksonXmlProperty(localName = "StandardRetur", namespace = "urn:oio:sagdok:3.0.0")
    private StandardRetur standardRetur;

    @JacksonXmlProperty(localName = "LaesResultat", namespace = "urn:oio:medarbejder:1.0.0")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<LaesResultat> laesResultater;

    public ListOutput() {}

    public StandardRetur getStandardRetur() {
        return standardRetur;
    }

    public void setStandardRetur(StandardRetur standardRetur) {
        this.standardRetur = standardRetur;
    }

    public List<LaesResultat> getLaesResultater() {
        return laesResultater;
    }

    public void setLaesResultater(List<LaesResultat> laesResultater) {
        this.laesResultater = laesResultater;
    }
}
