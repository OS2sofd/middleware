package dk.digitalidentity.cics.service.sofd;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SofdPersonPage(Set<SofdPerson> persons, String nextOffset) {}
