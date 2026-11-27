package com.dieta.personal.service;

import java.util.UUID;

import com.dieta.authentication.entity.PersonalData;
import com.dieta.authentication.entity.User;
import com.dieta.personal.dto.PersonalDataRecord;
import com.dieta.personal.dto.PersonalDataRequest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class PersonalDataService {
    @Inject
    EntityManager entityManager;

    public PersonalDataRecord find(UUID userId) {
        return entityManager.createQuery(
                        "SELECT data FROM PersonalData data WHERE data.user.id = :userId", PersonalData.class)
                .setParameter("userId", userId)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .map(this::toRecord)
                .orElse(null);
    }

    @Transactional
    public PersonalDataRecord save(UUID userId, PersonalDataRequest request) {
        User user = entityManager.find(User.class, userId);
        if (user == null || user.deletedAt != null) {
            return null;
        }

        PersonalData data = entityManager.createQuery(
                        "SELECT data FROM PersonalData data WHERE data.user.id = :userId", PersonalData.class)
                .setParameter("userId", userId)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .orElseGet(() -> {
                    PersonalData created = new PersonalData();
                    created.user = user;
                    entityManager.persist(created);
                    return created;
                });

        data.gender = request.gender();
        data.calculationSex = request.calculationSex();
        data.weightKg = request.weightKg();
        data.heightCm = request.heightCm();
        data.birthDate = request.birthDate();
        data.bodyFatPercentage = request.bodyFatPercentage();
        data.practicesActivity = request.practicesActivity();
        data.activityIntensity = request.activityIntensity();
        data.energyFormula = request.energyFormula();
        entityManager.flush();
        return toRecord(data);
    }

    private PersonalDataRecord toRecord(PersonalData data) {
        return new PersonalDataRecord(
                data.id,
                data.gender,
                data.calculationSex,
                data.weightKg,
                data.heightCm,
                data.birthDate,
                data.bodyFatPercentage,
                data.practicesActivity,
                data.activityIntensity,
                data.energyFormula,
                data.createdAt,
                data.updatedAt);
    }
}
