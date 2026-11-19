package dk.digitalidentity.dao.employment;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
interface EmploymentDao extends JpaRepository<Employment, Long> {

	List<Employment> findByCvr(String cvr);
	Employment findByCvrAndEmployeeId(String cvr, String employeeId);

	// the 90 days should match the limit in MedarbejderService.readDetails
	//     	LocalDateTime startDayThreeMonthsAgo = LocalDate.now().minusDays(90).atStartOfDay();
	// otherwise they get re-read again the following day
	@Modifying
	@Query(nativeQuery = true, value = "DELETE FROM employments WHERE stop_date IS NOT NULL and stop_date < CURRENT_TIMESTAMP - INTERVAL 90 DAY LIMIT 10000")
	void deleteOld();

}
