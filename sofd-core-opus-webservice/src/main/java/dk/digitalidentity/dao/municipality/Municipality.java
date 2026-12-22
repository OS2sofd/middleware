package dk.digitalidentity.dao.municipality;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "municipality")
public class Municipality {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, unique = true)
    private String cvr;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String municipalityCode;

    @Column(nullable = false)
    private String keystorePath;

    @Column(nullable = false)
    private String keystorePassword;

    @Column
    private String sofdUrl;

    @Column
    private String sofdApiKey;

    // TODO: compute these values at runtime, so the initial values are fine, but then we update them as we go

    // when bulk-reading, we will continue reading until we reach this value, after this value,
    // if we get an interval of 2000 employeeId's with 0 employements, we will stop reading,
    // but we will always read to at least this value
    @Column
    private long upperThreshold;
    
    // when bulk-reading, we read all employments with ID 1 to this value in one go, to speed it up (there will be few here)
    @Column
    private long lowerThreshold;

    @Column(nullable = false)
    private boolean active;
    
    @Column
    private String employmentTerm00;
    
    @Column
    private String employmentTerm01;

    @Column
    private String employmentTerm03;
    
    @Column
    private boolean useOuTags;
    
    @Column
    private boolean capitalizePosition;

}
