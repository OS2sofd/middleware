package dk.digitalidentity.cics.service.rc;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import dk.digitalidentity.cics.model.municipality.Municipality;
import dk.digitalidentity.cics.util.LinkUtil;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleCatalogueService {
    private static final String API_KEY_HEADER = "ApiKey";
    private static final String USERS_PATH = "api/v2/itsystem/{itSystemId}/users";

    private final RestClient restClient;

    public List<RcUser> fetchUsers(Municipality municipality) {
        String baseUrl = LinkUtil.normalizeBaseUrl(municipality.getRcUrl());

        List<RcUser> users = restClient.get()
                .uri(baseUrl + USERS_PATH, municipality.getRcItSystemId())
                .header(API_KEY_HEADER, municipality.getRcApiKey())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (users == null) {
            throw new IllegalStateException("Empty response from role catalogue for it-system " + municipality.getRcItSystemId());
        }

        return users;
    }
}
