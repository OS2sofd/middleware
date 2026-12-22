package dk.digitalidentity.brugertjek.controller.mvc.admin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import dk.digitalidentity.brugertjek.controller.mvc.admin.dto.AdConfigurationForm;
import dk.digitalidentity.brugertjek.dao.municipality.Municipality;
import dk.digitalidentity.brugertjek.dao.municipality.MunicipalityService;
import dk.digitalidentity.brugertjek.security.RequireAdminRole;
import dk.digitalidentity.brugertjek.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequireAdminRole
@RequiredArgsConstructor
public class AdConfigurationController {
	private static final int MAX_FIELD_LENGTH = 255;

	private final MunicipalityService municipalityService;
	private final SecurityUtil securityUtil;

	@GetMapping("/admin/ad")
	public String adConfiguration(Model model) {
		Municipality municipality = getMunicipality();

		AdConfigurationForm form = new AdConfigurationForm();
		form.setFilterEnabled(municipality.isAdFieldFilterEnabled());
		form.setVisibleFields(new ArrayList<>(municipality.getAdVisibleFields()));

		model.addAttribute("form", form);

		return "admin/ad-configuration";
	}

	@PostMapping("/admin/ad")
	public String saveAdConfiguration(@ModelAttribute("form") AdConfigurationForm form, Model model) {
		Municipality municipality = getMunicipality();

		List<String> fields = cleanFields(form.getVisibleFields());

		municipality.setAdFieldFilterEnabled(form.isFilterEnabled());
		municipality.setAdVisibleFields(fields);
		municipalityService.save(municipality);

		log.info("AD field filter updated for " + municipality.getName() + " (" + municipality.getCvr() + ") by " + securityUtil.getUserId() + ": enabled=" + municipality.isAdFieldFilterEnabled() + ", fields=" + fields);

		form.setVisibleFields(new ArrayList<>(fields));

		model.addAttribute("form", form);
		model.addAttribute("saved", true);

		return "admin/ad-configuration";
	}

	private Municipality getMunicipality() {
		if (!securityUtil.isAdConfigurationAllowed()) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		}

		Municipality municipality = municipalityService.findByCvr(securityUtil.getCvr());
		if (municipality == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Kan ikke finde konfiguration for CVR: " + securityUtil.getCvr());
		}

		return municipality;
	}

	// trims input, drops blank and overly long entries, and removes duplicates (AD attribute names are case-insensitive)
	private static List<String> cleanFields(List<String> input) {
		List<String> result = new ArrayList<>();
		if (input == null) {
			return result;
		}

		Set<String> seen = new HashSet<>();
		for (String field : input) {
			if (!StringUtils.hasText(field)) {
				continue;
			}

			String trimmed = field.trim();
			if (trimmed.length() > MAX_FIELD_LENGTH) {
				continue;
			}

			if (seen.add(trimmed.toLowerCase(Locale.ROOT))) {
				result.add(trimmed);
			}
		}

		return result;
	}
}
