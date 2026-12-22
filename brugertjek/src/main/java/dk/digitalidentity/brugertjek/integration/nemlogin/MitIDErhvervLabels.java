package dk.digitalidentity.brugertjek.integration.nemlogin;

// Danish display texts for values returned by NemLog-in. Unknown values are shown as NemLog-in returns them
public final class MitIDErhvervLabels {

	private MitIDErhvervLabels() {
	}

	public static String status(String status) {
		if (status == null) {
			return "Ukendt";
		}

		return switch (status.toLowerCase()) {
			case "active" -> "Aktiv";
			case "inactive" -> "Inaktiv";
			case "suspended" -> "Suspenderet";
			case "created" -> "Oprettet";
			case "deleted" -> "Slettet";
			case "revoked" -> "Spærret";
			default -> status;
		};
	}

	public static String credentialType(String type) {
		if (type == null) {
			return "Ukendt";
		}

		return switch (type) {
			case "LocalIdentityProvider" -> "Lokal credential";
			case "PrivateMitId" -> "MitID (privat)";
			default -> type;
		};
	}

	public static boolean isActive(String status) {
		return status != null && status.equalsIgnoreCase("active");
	}
}
