package dk.digitalidentity.integration.opus;

public class MedarbejderServiceException extends RuntimeException {
    private static final long serialVersionUID = 670671792579516931L;

	public MedarbejderServiceException(String message) {
        super(message);
    }

    public MedarbejderServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
