package dk.digitalidentity.config;

public class MunicipalityContext {
	private static final ThreadLocal<String> currentMunicipalityCvr = new ThreadLocal<>();

	public static void setCurrentMunicipality(String cvr) {
		currentMunicipalityCvr.set(cvr);
	}

	public static String getCurrentMunicipality() {
		return currentMunicipalityCvr.get();
	}

	public static void clear() {
		currentMunicipalityCvr.remove();
	}
}
