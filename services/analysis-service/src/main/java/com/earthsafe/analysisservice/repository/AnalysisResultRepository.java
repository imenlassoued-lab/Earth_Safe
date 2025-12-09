package com.earthsafe.analysisservice.repository;

import com.earthsafe.analysisservice.model.AnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {
    List<AnalysisResult> findBySensorId(Integer sensorId);
    List<AnalysisResult> findByAnomalyDetected(Boolean anomalyDetected);
}
