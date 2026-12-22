package dk.digitalidentity.brugertjek.integration.nemlogin;

// NemLog-in rejected every search request (CPR, email) - our request format needs fixing
public class MitIDErhvervSearchUnsupportedException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public MitIDErhvervSearchUnsupportedException(String message) {
		super(message);
	}
}
