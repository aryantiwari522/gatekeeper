package in.aryan.gatekeeper.management.repository;

import in.aryan.gatekeeper.management.entity.ManagementUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ManagementUserRepository extends JpaRepository<ManagementUser, Long> {

    Optional<ManagementUser> findByUsername(String username);

    boolean existsByOrganizationId(Long organizationId);

    boolean existsByUsername(String username);

    Optional<ManagementUser> findByOrganizationId(Long organizationId);
}
