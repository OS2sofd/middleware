package dk.digitalidentity.cics.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import dk.digitalidentity.cics.model.municipality.Municipality;
import dk.digitalidentity.cics.model.municipality.MunicipalityService;
import dk.digitalidentity.cics.service.rc.RoleCatalogueService;
import dk.digitalidentity.cics.service.rc.RcUser;
import dk.digitalidentity.cics.service.sofd.CreateAccountOrder;
import dk.digitalidentity.cics.service.sofd.SofdAccountOrder;
import dk.digitalidentity.cics.service.sofd.SofdPerson;
import dk.digitalidentity.cics.service.sofd.SofdService;
import dk.digitalidentity.cics.service.sofd.SofdUser;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountOrderService {
    private static final String ACTIVE_DIRECTORY_USER_TYPE = "ACTIVE_DIRECTORY";
    private static final String CREATE_ORDER_TYPE = "CREATE";
    private static final String KSPCICS_USER_TYPE = "KSPCICS";

    private final MunicipalityService municipalityService;
    private final RoleCatalogueService roleCatalogueService;
    private final SofdService sofdService;

    // main loop of the entire project. Per municipality fetch the users in their CICS it-system from the role catalogue,
    // then fetch SOFD persons and orders, and order a KSPCICS account for everyone who doesn't have one yet
    public void executeTask() {
        List<Municipality> all = municipalityService.findAll();

        if (all.isEmpty()) {
            log.warn("No municipalities available... aborting");
            return;
        }

        for (Municipality municipality : all) {
            if (municipality.isDisabledOrHasInvalidFields()) {
                log.warn("Skipping municipality '{}' (id: {}): disabled or missing required configuration", municipality.getName(), municipality.getId());
                continue;
            }

            try {
                processMunicipality(municipality);
            }
            catch (Exception ex) {
                log.error("Failed to process municipality '{}' (id: {})", municipality.getName(), municipality.getId(), ex);
            }
        }
    }

    private void processMunicipality(Municipality municipality) {
        List<RcUser> usersInRoleCatalogue = roleCatalogueService.fetchUsers(municipality);
        if (usersInRoleCatalogue.isEmpty()) {
            return;
        }

        Map<String, SofdPerson> personsByAdUserId = mapPersonsByAdUserId(sofdService.getPersons(municipality));
        Set<String> personUuidsWithOpenOrder = findPersonUuidsWithOpenOrder(sofdService.getOrders(municipality, KSPCICS_USER_TYPE));

        int created = 0;
        for (RcUser user : usersInRoleCatalogue) {
            if (!StringUtils.hasText(user.userId())) {
                continue;
            }

            SofdPerson person = personsByAdUserId.get(user.userId().toLowerCase(Locale.ROOT));
            if (person == null) {
                continue;
            }

            if (person.deleted() || person.disableAccountOrdersCreate()) {
                continue;
            }

            if (hasUserOfType(person, KSPCICS_USER_TYPE) || personUuidsWithOpenOrder.contains(person.uuid())) {
                continue;
            }

            try {
                sofdService.createAccountOrder(municipality, CreateAccountOrder.create(person.uuid(), KSPCICS_USER_TYPE, null));
                // a person with several AD accounts can appear more than once, only order once per run
                personUuidsWithOpenOrder.add(person.uuid());
                created++;
                log.info("Created KSPCICS account order for AD user '{}' in municipality '{}'", user.userId(), municipality.getName());
            }
            catch (Exception ex) {
                log.error("Failed to create KSPCICS account order for AD user '{}' in municipality '{}'", user.userId(), municipality.getName(), ex);
            }
        }

        log.info("Created {} KSPCICS account orders for municipality '{}'", created, municipality.getName());
    }

    private static Map<String, SofdPerson> mapPersonsByAdUserId(List<SofdPerson> persons) {
        Map<String, SofdPerson> result = new HashMap<>();

        for (SofdPerson person : persons) {
            if (person.users() == null) {
                continue;
            }

            for (SofdUser user : person.users()) {
                if (ACTIVE_DIRECTORY_USER_TYPE.equals(user.userType()) && StringUtils.hasText(user.userId())) {
                    result.putIfAbsent(user.userId().toLowerCase(Locale.ROOT), person);
                }
            }
        }

        return result;
    }

    private static Set<String> findPersonUuidsWithOpenOrder(List<SofdAccountOrder> orders) {
        return orders.stream()
                .filter(order -> CREATE_ORDER_TYPE.equals(order.orderType()))
                .map(SofdAccountOrder::personUuid)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private static boolean hasUserOfType(SofdPerson person, String userType) {
        return person.users() != null && person.users().stream().anyMatch(user -> userType.equals(user.userType()));
    }
}
