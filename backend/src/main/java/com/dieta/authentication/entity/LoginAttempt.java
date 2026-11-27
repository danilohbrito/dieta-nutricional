package com.dieta.authentication.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "login_attempts")
public class LoginAttempt extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    @JdbcTypeCode(SqlTypes.INET)
    @Column(name = "ip_address", nullable = false, columnDefinition = "inet")
    public String ipAddress;

    @Column(name = "normalized_email", length = 320)
    public String normalizedEmail;

    @Column(nullable = false)
    public boolean succeeded;

    @Column(name = "failure_reason", length = 50)
    public String failureReason;

    @CreationTimestamp
    @Column(name = "attempted_at", nullable = false, updatable = false)
    public OffsetDateTime attemptedAt;
}