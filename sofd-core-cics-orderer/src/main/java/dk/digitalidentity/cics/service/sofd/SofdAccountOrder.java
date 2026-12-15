package dk.digitalidentity.cics.service.sofd;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Account order as returned by SOFD. orderType is e.g. CREATE/DEACTIVATE/DELETE,
 * status is e.g. PENDING/CREATED/FAILED/PENDING_APPROVAL. Kept as strings so new
 * values in SOFD don't break deserialization.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SofdAccountOrder(
        long id,
        String personUuid,
        String userType,
        String orderType,
        String status,
        String requestedUserId,
        String actualUserId) {}
