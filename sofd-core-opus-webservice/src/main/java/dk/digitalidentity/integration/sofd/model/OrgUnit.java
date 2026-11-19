package dk.digitalidentity.integration.sofd.model;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrgUnit {
    private String uuid;
    private String master;
    private String masterId;
    private boolean deleted;
    private String name;
    private Set<OrgUnitTag> tags;
}
