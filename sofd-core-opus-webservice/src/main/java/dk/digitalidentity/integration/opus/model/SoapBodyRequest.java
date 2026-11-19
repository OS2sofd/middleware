package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SoapBodyRequest {

    @JacksonXmlProperty(localName = "ListInput", namespace = "urn:oio:medarbejder:1.0.0")
    private ListInput listInput;

    public SoapBodyRequest() {}

    public SoapBodyRequest(ListInput listInput) {
        this.listInput = listInput;
    }

    public ListInput getListInput() {
        return listInput;
    }

    public void setListInput(ListInput listInput) {
        this.listInput = listInput;
    }
}
