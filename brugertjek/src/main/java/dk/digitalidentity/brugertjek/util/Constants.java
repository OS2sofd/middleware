package dk.digitalidentity.brugertjek.util;

public class Constants {
	public static final String ROLE_ADMINISTRATOR = "ROLE_ADMINISTRATOR";
	public static final String ROLE_SUPPORTER = "ROLE_SUPPORTER";
	public static final String ROLE_CPR_ACCESS = "ROLE_CPR_ACCESS";
	public static final String ROLE_USER = "ROLE_USER";

	public static final String KOMBIT_UUID = "kombitUUID";
	public static final String USER_ID = "userId";
	public static final String UPN = "upn";
	// CPR of the looked-up person, found through OS2sofd. Only kept server-side, used for the MitID Erhverv lookup
	public static final String CPR = "cpr";
	// email of the looked-up person from OS2sofd, used as fallback search criteria in MitID Erhverv
	public static final String EMAIL = "email";
	public static final String AFFILIATIONS = "affiliations";
	
	public static final String STATUS_SUCCESS = "success";
	public static final String STATUS_WARNING = "warning";
	public static final String STATUS_ERROR = "danger";
}
