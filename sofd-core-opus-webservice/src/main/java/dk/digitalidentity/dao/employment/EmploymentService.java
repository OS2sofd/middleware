package dk.digitalidentity.dao.employment;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmploymentService {
	private final EmploymentDao employmentDao;

	public Employment save(Employment employment) {
		return employmentDao.save(employment);
	}

	public void saveAll(List<Employment> employments) {
		employmentDao.saveAll(employments);
	}

	public List<Employment> getByCvr(String cvr) {
		return employmentDao.findByCvr(cvr);
	}

	public void deleteAll(List<Employment> employments) {
		employmentDao.deleteAll(employments);
	}

	@Transactional
	public void cleanup() {
		employmentDao.deleteOld();
	}

	public Employment getByCvrAndEmployeeId(String cvr, String employeeId) {
		return employmentDao.findByCvrAndEmployeeId(cvr, employeeId);
	}
}
