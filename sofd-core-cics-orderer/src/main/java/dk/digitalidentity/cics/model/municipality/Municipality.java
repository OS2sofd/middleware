package dk.digitalidentity.cics.model.municipality;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import org.springframework.util.StringUtils;

@Getter
@Entity
public class Municipality {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column
	private String name;

	@Column
	private String sofdUrl;

	@Column
	private String sofdApiKey;

	@Column
	private String rcUrl;

	@Column
	private String rcApiKey;

	@Column
	private Long rcItSystemId;

	@Column
	private boolean enabled;

	public boolean isDisabledOrHasInvalidFields() {
		if (!enabled) {
			return true;
		}

		return !StringUtils.hasText(name)
				|| !StringUtils.hasText(sofdUrl)
				|| !StringUtils.hasText(sofdApiKey)
				|| !StringUtils.hasText(rcUrl)
				|| !StringUtils.hasText(rcApiKey)
				|| rcItSystemId == null;
	}
}
