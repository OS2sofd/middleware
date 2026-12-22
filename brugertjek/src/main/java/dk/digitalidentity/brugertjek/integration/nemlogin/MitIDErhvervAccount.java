package dk.digitalidentity.brugertjek.integration.nemlogin;

import java.util.List;

import dk.digitalidentity.brugertjek.integration.nemlogin.model.AssignedRole;
import dk.digitalidentity.brugertjek.integration.nemlogin.model.Authenticator;
import lombok.Getter;
import lombok.Setter;

// a MitID Erhverv account, with its credentials and roles, as shown in the MitID Erhverv tab
@Getter
@Setter
public class MitIDErhvervAccount {
	private String uuid;
	private String rid;
	private String status;
	private String name;
	private String email;

	// null if the lookup failed
	private List<Authenticator> credentials;
	private List<AssignedRole> roles;

	public String getStatusText() {
		return MitIDErhvervLabels.status(status);
	}

	public boolean isActive() {
		return MitIDErhvervLabels.isActive(status);
	}
}
