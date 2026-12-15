package dk.digitalidentity.cics.service.sofd;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import dk.digitalidentity.cics.model.municipality.Municipality;
import dk.digitalidentity.cics.util.LinkUtil;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SofdService {
    private static final String API_KEY_HEADER = "ApiKey";
    private static final int PAGE_SIZE = 1000;

    private static final String PERSONS_PATH = "api/v2/persons?size={size}&offset={offset}";
    private static final String ORDERS_PATH = "api/account/{userType}/all";
    private static final String CREATE_ORDER_PATH = "api/account";

    private final RestClient restClient;

    /**
     * Fetches all persons using SOFD's offset paging: each response carries the uuid of
     * its last person as nextOffset, which is sent as offset for the next page.
     * Paging stops when a page comes back empty.
     */
    public List<SofdPerson> getPersons(Municipality municipality) {
        String baseUrl = LinkUtil.normalizeBaseUrl(municipality.getSofdUrl());
        List<SofdPerson> result = new ArrayList<>();
        String offset = "";

        while (true) {
            SofdPersonPage page = restClient.get()
                    .uri(baseUrl + PERSONS_PATH, PAGE_SIZE, offset)
                    .header(API_KEY_HEADER, municipality.getSofdApiKey())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(SofdPersonPage.class);

            if (page == null) {
                throw new IllegalStateException("Empty response from SOFD when fetching persons for municipality " + municipality.getName());
            }

            if (page.persons() == null || page.persons().isEmpty()) {
                break;
            }

            result.addAll(page.persons());

            if (!StringUtils.hasText(page.nextOffset())) {
                break;
            }
            offset = page.nextOffset();
        }

        log.info("Fetched {} persons from SOFD for municipality {}", result.size(), municipality.getName());
        return result;
    }

    public List<SofdAccountOrder> getOrders(Municipality municipality, String userType) {
        String baseUrl = LinkUtil.normalizeBaseUrl(municipality.getSofdUrl());

        List<SofdAccountOrder> orders = restClient.get()
                .uri(baseUrl + ORDERS_PATH, userType)
                .header(API_KEY_HEADER, municipality.getSofdApiKey())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (orders == null) {
            throw new IllegalStateException("Empty response from SOFD when fetching " + userType + " orders for municipality " + municipality.getName());
        }

        return orders;
    }

    public SofdAccountOrder createAccountOrder(Municipality municipality, CreateAccountOrder order) {
        String baseUrl = LinkUtil.normalizeBaseUrl(municipality.getSofdUrl());

        return restClient.post()
                .uri(baseUrl + CREATE_ORDER_PATH)
                .header(API_KEY_HEADER, municipality.getSofdApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(order)
                .retrieve()
                .body(SofdAccountOrder.class);
    }
}
