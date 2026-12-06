package in.aryan.gatekeeper.management.dto.responseDto;

import in.aryan.gatekeeper.management.constants.OrganizationStatus;
import in.aryan.gatekeeper.management.entity.Organization;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class OrganizationResponse {
    private Long id;
    private String name;
    private String slug;
    private OrganizationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


    public static OrganizationResponse fromEntity(Organization organization) {
        return new OrganizationResponse(organization.getId(),
                organization.getName(), organization.getSlug(),
                organization.getStatus(), organization.getCreatedAt(),
                organization.getUpdatedAt());
    }
}
