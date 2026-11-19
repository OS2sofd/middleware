package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JsonIgnoreProperties(ignoreUnknown = true)
@JacksonXmlRootElement(localName = "Envelope", namespace = "http://schemas.xmlsoap.org/soap/envelope/")
public class SoapEnvelopeRequest {

    @JacksonXmlProperty(localName = "Body", namespace = "http://schemas.xmlsoap.org/soap/envelope/")
    private SoapBodyRequest body;

    public SoapEnvelopeRequest() {}

    public SoapEnvelopeRequest(SoapBodyRequest body) {
        this.body = body;
    }

    public SoapEnvelopeRequest(ListInput listInput) {
        this.body = new SoapBodyRequest(listInput);
    }

    public SoapBodyRequest getBody() {
        return body;
    }

    public void setBody(SoapBodyRequest body) {
        this.body = body;
    }
}
