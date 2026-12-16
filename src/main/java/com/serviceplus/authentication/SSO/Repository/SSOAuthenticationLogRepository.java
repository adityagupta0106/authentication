package com.serviceplus.authentication.SSO.Repository;

import com.serviceplus.authentication.SSO.Entity.SSOAuthenticationLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SSOAuthenticationLogRepository extends JpaRepository<SSOAuthenticationLog, Long> {
}
