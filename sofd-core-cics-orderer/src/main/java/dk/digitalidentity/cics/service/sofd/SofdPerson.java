package dk.digitalidentity.cics.service.sofd;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SofdPerson(
        String uuid,
        String firstname,
        String surname,
        String chosenName,
        boolean deleted,
        boolean disableAccountOrdersCreate,
        Set<SofdUser> users) {}
