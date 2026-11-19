package dk.digitalidentity.dao.municipality;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MunicipalityService {
	private final MunicipalityDao municipalityDao;

	public Municipality getByCvr(String cvr) {
		return municipalityDao.findByCvr(cvr);
	}

	public List<Municipality> getAll() {
		return municipalityDao.findAll();
	}

	public Municipality save(Municipality municipality) {
		return municipalityDao.save(municipality);
	}
}
