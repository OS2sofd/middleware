package dk.digitalidentity.integration.opus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RegistreringFraFilter {

    @JacksonXmlProperty(localName = "TidsstempelDatoTid", namespace = "urn:oio:sagdok:3.0.0")
    private String tidsstempelDatoTid;

    @JacksonXmlProperty(localName = "GraenseIndikator", namespace = "urn:oio:sagdok:3.0.0")
    private boolean graenseIndikator;

    public RegistreringFraFilter() {}

    public RegistreringFraFilter(String tidsstempelDatoTid, boolean graenseIndikator) {
        this.tidsstempelDatoTid = tidsstempelDatoTid;
        this.graenseIndikator = graenseIndikator;
    }

    public String getTidsstempelDatoTid() {
        return tidsstempelDatoTid;
    }

    public void setTidsstempelDatoTid(String tidsstempelDatoTid) {
        this.tidsstempelDatoTid = tidsstempelDatoTid;
    }

    public boolean isGraenseIndikator() {
        return graenseIndikator;
    }

    public void setGraenseIndikator(boolean graenseIndikator) {
        this.graenseIndikator = graenseIndikator;
    }
}
