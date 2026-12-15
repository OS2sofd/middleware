package dk.digitalidentity.cics.model.municipality;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MunicipalityService {
    private final MunicipalityDao municipalityDao;

    public List<Municipality> findAll() {
        return municipalityDao.findAll();
    }
}
