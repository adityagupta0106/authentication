package com.serviceplus.authentication.SSO.Repository;
import com.serviceplus.authentication.SSO.Entity.UserSSOMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserSSOMappingRepository extends JpaRepository<UserSSOMapping, Long> {

    Optional<UserSSOMapping> findByTenantIdAndProviderAndProviderUserId(
            String tenantId,
            String provider,
            String providerUserId
    );
}
