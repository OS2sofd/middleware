package dk.digitalidentity.brugertjek.integration.nemlogin;

// what we know about the person from OS2sofd. CPR is required, email is used as fallback search criteria
public record MitIDErhvervSearch(String userId, String cpr, String email) {
}
