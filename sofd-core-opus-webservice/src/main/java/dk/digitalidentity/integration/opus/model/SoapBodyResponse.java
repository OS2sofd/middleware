package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SoapBodyResponse {

    @JacksonXmlProperty(localName = "ListOutput", namespace = "urn:oio:medarbejder:1.0.0")
    private ListOutput listOutput;

    public SoapBodyResponse() {}

    public ListOutput getListOutput() {
        return listOutput;
    }

    public void setListOutput(ListOutput listOutput) {
        this.listOutput = listOutput;
    }
}
