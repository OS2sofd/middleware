package dk.digitalidentity.dao.municipality;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
interface MunicipalityDao extends JpaRepository<Municipality, Long> {

	Municipality findByCvr(String cvr);

}
