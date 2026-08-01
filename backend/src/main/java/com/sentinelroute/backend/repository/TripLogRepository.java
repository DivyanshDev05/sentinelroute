package com.sentinelroute.backend.repository;

import com.sentinelroute.backend.model.TripLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TripLogRepository extends JpaRepository<TripLog, UUID> {}