package com.serviceplus.authentication.SSO.Entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

import static com.serviceplus.authentication.util.ApplicationConstants.SP_SCHEMA_NAME;

@Entity
@Table(name = "user_sso_mapping", schema = SP_SCHEMA_NAME,
        uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "provider", "provider_user_id"}))
public class UserSSOMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id")
    private String tenantId;

    @Column(nullable = false)
    private String provider;

    private String issuer;

    @Column(name = "provider_user_id", nullable = false)
    private String providerUserId;

    @Column(name = "provider_account_id", nullable = false)
    private String providerAccountId;

    @Column(name = "internal_user_id", nullable = false)
    private Long internalUserId;

    @Column(name = "mapping_type", nullable = false)
    private String mappingType;

    @Column(name = "created_on")
    private OffsetDateTime createdOn;

    @PrePersist
    public void prePersist() {
        createdOn = OffsetDateTime.now();
    }

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getProviderUserId() {
        return providerUserId;
    }

    public void setProviderUserId(String providerUserId) {
        this.providerUserId = providerUserId;
    }

    public Long getInternalUserId() {
        return internalUserId;
    }

    public void setInternalUserId(Long internalUserId) {
        this.internalUserId = internalUserId;
    }

    public String getMappingType() {
        return mappingType;
    }

    public void setMappingType(String mappingType) {
        this.mappingType = mappingType;
    }

    public OffsetDateTime getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(OffsetDateTime createdOn) {
        this.createdOn = createdOn;
    }

    public String getProviderAccountId() {
        return providerAccountId;
    }

    public void setProviderAccountId(String providerAccountId) {
        this.providerAccountId = providerAccountId;
    }
}
