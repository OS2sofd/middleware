package dk.digitalidentity.brugertjek.controller.mvc.admin.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdConfigurationForm {
	private boolean filterEnabled;
	private List<String> visibleFields = new ArrayList<>();
}
