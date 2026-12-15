package dk.digitalidentity.cics.service.sofd;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SofdUser(
        String uuid,
        String userId,
        String userType,
        String kombitUuid,
        String employeeId,
        Boolean disabled,
        boolean prime) {}
