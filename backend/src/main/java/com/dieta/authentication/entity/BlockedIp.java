package com.dieta.authentication.entity;

import java.time.OffsetDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "blocked_ips")
public class BlockedIp extends PanacheEntityBase {
    @Id
    @JdbcTypeCode(SqlTypes.INET)
    @Column(name = "ip_address", nullable = false, columnDefinition = "inet")
    public String ipAddress;

    @Column(name = "blocked_at", nullable = false)
    public OffsetDateTime blockedAt;

    @Column(name = "expires_at", nullable = false)
    public OffsetDateTime expiresAt;

    @Column(nullable = false, length = 50)
    public String reason;

    @Column(nullable = false)
    public boolean active = true;
}