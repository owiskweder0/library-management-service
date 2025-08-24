package com.library.management.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class CustomLockRepositoryImpl implements CustomLockRepository {

    @PersistenceContext
    private EntityManager entityManager;

    private long getLockKey(UUID uuid) {
        // Postgres advisory lock function requires a BIGINT key.
        // We can create a deterministic BIGINT from a UUID.
        return uuid.getMostSignificantBits() ^ uuid.getLeastSignificantBits();
    }

    @Override
    @Transactional
    public void acquireLock(UUID bookInstanceId) {
        long lockKey = getLockKey(bookInstanceId);
        entityManager.createNativeQuery("SELECT pg_advisory_lock(:key)")
                .setParameter("key", lockKey)
                .getSingleResult();
    }

    @Override
    @Transactional
    public void releaseLock(UUID bookInstanceId) {
        long lockKey = getLockKey(bookInstanceId);
        entityManager.createNativeQuery("SELECT pg_advisory_unlock(:key)")
                .setParameter("key", lockKey)
                .getSingleResult();
    }
}