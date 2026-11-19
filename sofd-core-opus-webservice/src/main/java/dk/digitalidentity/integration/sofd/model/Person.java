package dk.digitalidentity.integration.sofd.model;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
// the equals does NOT detect changes, just that this is the same logical person
@EqualsAndHashCode(of = { "uuid" })
public class Person {
	private String uuid;
	private String master;
	private boolean deleted;
	private String cpr;
	private String firstname;
	private String surname;
	private Set<User> users;
	private Set<Affiliation> affiliations;	
}
