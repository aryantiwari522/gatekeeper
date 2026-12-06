package in.aryan.gatekeeper.management.dto.requestDto;

import in.aryan.gatekeeper.management.constants.OrganizationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrganizationStatusRequest {

    @NotNull
    private OrganizationStatus status;
}
