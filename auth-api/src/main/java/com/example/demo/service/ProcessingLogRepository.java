package com.example.demo.service;

import com.example.demo.entity.ProcessingLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProcessingLogRepository
        extends JpaRepository<ProcessingLog, UUID> {
}