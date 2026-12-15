package dk.digitalidentity.cics.service.sofd;

/**
 * Request body for SOFD's POST /api/account.
 * chosenUserId may be null, in which case SOFD generates the username.
 */
public record CreateAccountOrder(
        String personUuid,
        String userType,
        String affiliationUuid,
        String chosenUserId,
        String orderType) {

    public static CreateAccountOrder create(String personUuid, String userType, String affiliationUuid) {
        return new CreateAccountOrder(personUuid, userType, affiliationUuid, null, "CREATE");
    }
}
