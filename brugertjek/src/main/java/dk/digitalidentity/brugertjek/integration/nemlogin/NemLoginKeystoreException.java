package dk.digitalidentity.brugertjek.integration.nemlogin;

// the municipality's NemLog-in keystore could not be loaded
public class NemLoginKeystoreException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public NemLoginKeystoreException(String message, Throwable cause) {
		super(message, cause);
	}
}
