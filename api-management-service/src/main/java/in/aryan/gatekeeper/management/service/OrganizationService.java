package in.aryan.gatekeeper.management.service;

import in.aryan.gatekeeper.management.constants.OrganizationStatus;
import in.aryan.gatekeeper.management.dto.requestDto.OrganizationRequest;
import in.aryan.gatekeeper.management.dto.requestDto.OrganizationStatusRequest;
import in.aryan.gatekeeper.management.dto.requestDto.TenantAdminRequest;
import in.aryan.gatekeeper.management.dto.responseDto.OrganizationResponse;
import in.aryan.gatekeeper.management.dto.responseDto.TenantAdminResponse;
import in.aryan.gatekeeper.management.entity.ManagementUser;
import in.aryan.gatekeeper.management.entity.Organization;
import in.aryan.gatekeeper.management.entity.Role;
import in.aryan.gatekeeper.management.exception.ApiException;
import in.aryan.gatekeeper.management.repository.ManagementUserRepository;
import in.aryan.gatekeeper.management.repository.OrganizationRepository;
import in.aryan.gatekeeper.management.repository.RoleRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final ManagementUserRepository managementUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public OrganizationService(OrganizationRepository organizationRepository, ManagementUserRepository managementUserRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.organizationRepository = organizationRepository;
        this.managementUserRepository = managementUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public OrganizationResponse create(@Valid OrganizationRequest request) {
        long startedAt = System.nanoTime();

        checkUnique(request.getName(), request.getSlug(), null);

        Organization organization = new Organization();
        organization.setName(request.getName());
        organization.setSlug(request.getSlug());
        organization.setStatus(OrganizationStatus.PENDING);
        organization.setCreatedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());

        organizationRepository.save(organization);

        return OrganizationResponse.fromEntity(organization);
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> findAll() {
        return organizationRepository.findAllByStatusNot(OrganizationStatus.DELETED).stream()
                .map(OrganizationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrganizationResponse findById(Long id) {
        return OrganizationResponse.fromEntity(getOrganizationById(id));
    }

    @Transactional
    public OrganizationResponse update(Long id, @Valid OrganizationRequest request) {

        long startedAt = System.nanoTime();
        Organization organization = getOrganizationById(id);
        checkUnique(request.getName(), request.getSlug(), id);

        organization.setName(request.getName());
        organization.setSlug(request.getSlug());
        organization.setUpdatedAt(LocalDateTime.now());

        return OrganizationResponse.fromEntity(organization);
    }

    @Transactional
    public OrganizationResponse changeStatus(Long id, OrganizationStatusRequest request) {

        long startedAt = System.nanoTime();
        Organization organization = getOrganizationById(id);

        if (organization.getStatus() == OrganizationStatus.DELETED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot change status to Deleted");
        }
        organization.setStatus(request.getStatus());
        organization.setUpdatedAt(LocalDateTime.now());

        return OrganizationResponse.fromEntity(organization);
    }

    @Transactional
    public void delete(Long id) {
        long startedAt = System.nanoTime();
        Organization organization = getOrganizationById(id);
        organization.setStatus(OrganizationStatus.DELETED); //Soft delete
        organization.setUpdatedAt(LocalDateTime.now());
        organization.setDeletedAt(LocalDateTime.now());
    }

    // ------------------------CRUD - Talend ADMIN Creation , Read, Update, Delete------------------------

    @Transactional
    public TenantAdminResponse createTenantAdmin(Long organizationId, TenantAdminRequest request) {
        long startedAt = System.nanoTime();
        Organization organization = getOrganizationById(organizationId);

        if(managementUserRepository.existsByOrganizationId(organizationId)) {
            // Handle case where tenant admin already exists
            throw new ApiException(HttpStatus.BAD_REQUEST, "Tenant admin already exists for this organization");
        }

        if(managementUserRepository.existsByUsername(request.getUsername())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "User with this username already exists");
        }

        Role role = roleRepository.findByName("TENANT_ADMIN")
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Role not found"));

        ManagementUser tenantAdmin = new ManagementUser();
        tenantAdmin.setOrganization(organization);
        tenantAdmin.setRole(role);
        tenantAdmin.setUsername(request.getUsername());
        tenantAdmin.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        tenantAdmin.setEnabled(request.isEnabled());
        tenantAdmin.setCreatedAt(LocalDateTime.now());
        tenantAdmin.setUpdatedAt(LocalDateTime.now());
        managementUserRepository.save(tenantAdmin);
        return TenantAdminResponse.fromEntity(tenantAdmin);
    }

    @Transactional(readOnly = true)
    public TenantAdminResponse getTenantAdmin(Long organizationId) {
        return TenantAdminResponse.fromEntity(getTenantAdminById(organizationId));
    }

    @Transactional
    public TenantAdminResponse updateTenantAdmin(Long organizationId, TenantAdminRequest request) {
        long startedAt = System.nanoTime();
        ManagementUser tenantAdmin = getTenantAdminById(organizationId);

        if(!tenantAdmin.getUsername().equals(request.getUsername()) && managementUserRepository.existsByUsername(request.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "User with this username already exists");
        }

        tenantAdmin.setUsername(request.getUsername());
        tenantAdmin.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        tenantAdmin.setEnabled(request.isEnabled());
        tenantAdmin.setUpdatedAt(LocalDateTime.now());

        return TenantAdminResponse.fromEntity(tenantAdmin);
    }

    @Transactional
    public void deleteTenantAdmin(Long organizationId) {
        long startedAt = System.nanoTime();
        ManagementUser tenantAdmin = getTenantAdminById(organizationId);
        managementUserRepository.delete(tenantAdmin);
    }

    // Private Helper Methods

    private ManagementUser getTenantAdminById(Long organizationId) {
        getOrganizationById(organizationId);
        return managementUserRepository.findByOrganizationId(organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tenant administrator not found"));
    }

    private Organization getOrganizationById(Long id) {
        return organizationRepository.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found"));
    }

    private void checkUnique(String name, String slug, Long currentId) {
        if(organizationRepository.existsByNameIgnoreCase(name)) {
            Organization current = currentId == null ?
                    null : organizationRepository.findById(currentId).orElse(null);

            if(current == null || !current.getName().equalsIgnoreCase(name)) {
                throw new ApiException(HttpStatus.CONFLICT, "Organization name already exists");
            }
        }

        if(organizationRepository.existsBySlugIgnoreCase(slug)) {
            Organization current = currentId == null ?
                    null : organizationRepository.findById(currentId).orElse(null);

            if(current == null || !current.getSlug().equalsIgnoreCase(slug)) {
                throw new ApiException(HttpStatus.CONFLICT, "Organization slug already exists");
            }
        }
    }


}
