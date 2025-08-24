package com.library.management.repository;

import java.util.UUID;

public interface CustomLockRepository {
    void acquireLock(UUID bookInstanceId);
    void releaseLock(UUID bookInstanceId);
}