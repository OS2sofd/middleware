package dk.digitalidentity.cics.service.rc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RcUser(String uuid, String userId, String extUuid, String name, String extId) {}
