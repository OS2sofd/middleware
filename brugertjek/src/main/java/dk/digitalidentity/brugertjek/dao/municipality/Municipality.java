package dk.digitalidentity.brugertjek.dao.municipality;

import java.util.ArrayList;
import java.util.List;

import org.springframework.util.StringUtils;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity(name = "municipality")
public class Municipality {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@Column
	private String name;

	@Column
	private String cvr;

	@Column
	private String sofdUrl;
	
	@Column
	private String sofdApikey;
	
	@Column
	private String rolecatalogUrl;

	@Column
	private String rolecatalogApikey;

	@Column
	private boolean nexusEnabled;

	@Column
	private String os2faktorUrl;

	@Column
	private String os2faktorApikey;

	@Column
	private String os2faktorDomain;

	@Column
	private String adApikey;

	@Column
	private String adCprfield;
	
	@Column(name = "ad_v3")
	private boolean adV3;

	// when enabled, only the AD attributes listed in adVisibleFields are shown on the AD result page
	@Column
	private boolean adFieldFilterEnabled;

	// loaded eagerly, as municipalities are cached outside of any open session
	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "municipality_ad_field", joinColumns = @JoinColumn(name = "municipality_id"))
	@OrderColumn(name = "sort_order")
	@Column(name = "field_name")
	private List<String> adVisibleFields = new ArrayList<>();

	@Column
	private boolean allowUserLogin;

	@Column
	private boolean disabled;

	@Column
	private String entraClientId;

	@Column
	private String entraTenantId;

	@Column
	private String entraClientSecret;

	// keystore (PKCS12) used for mTLS against the NemLog-in IdM API (MitID Erhverv)
	@Column
	private String nemloginKeystorePath;

	@Column
	private String nemloginKeystorePassword;

	@Transient
	public boolean isNemloginEnabled() {
		return StringUtils.hasText(nemloginKeystorePath) && StringUtils.hasText(nemloginKeystorePassword);
	}

	@Transient
	public boolean isEntraEnabled() {
		return StringUtils.hasText(entraClientId) && StringUtils.hasText(entraTenantId) && StringUtils.hasText(entraClientSecret);
	}
	
	@Transient
	public boolean isAdEnabled() {
		return StringUtils.hasText(adApikey);
	}

	@Transient
	public boolean isOS2faktorEnabled() {
		return StringUtils.hasText(os2faktorUrl) && StringUtils.hasText(os2faktorApikey) && StringUtils.hasText(os2faktorDomain);
	}
	
	@Transient
	public boolean isOS2sofdEnabled() {
		return StringUtils.hasText(sofdUrl) && StringUtils.hasText(sofdApikey);
	}
	
	@Transient
	public boolean isRolecatalogEnabled() {
		return StringUtils.hasText(rolecatalogUrl) && StringUtils.hasText(rolecatalogApikey);
	}
}
