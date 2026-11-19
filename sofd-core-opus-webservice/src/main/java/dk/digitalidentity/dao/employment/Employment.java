package dk.digitalidentity.dao.employment;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Audited
@Getter
@Setter
@Entity
@Table(name = "employments")
public class Employment {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, unique = true)
    private String cvr;

    @Column(nullable = false)
    private String employeeId;

    @Column(nullable = false)
    private String losId;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column
    private LocalDate stopDate;

    @Column(nullable = false)
    private String employmentTerms;

    @Column(nullable = false)
    private String employmentTermsText;

    @Column(nullable = false)
    private String positionName;

    @Column
    private String positionId;

    @Column
    private boolean manager;

    @Column(nullable = false)
    private String cpr;

    @Column(nullable = false)
    private String firstname;

    @Column(nullable = false)
    private String surname;

    @Column
    private Double workingHoursNumerator;

    @Column
    private Double workingHoursDenominator;

    @Column
    private String userId;

    @Column
    private String payGrade;
    
    @NotAudited
    @Column
    private LocalDateTime lastUpdated;
}
