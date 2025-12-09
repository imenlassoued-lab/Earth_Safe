package com.earthsafe.analysisservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "analysis_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisResult {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "sensor_id", nullable = false)
    private Integer sensorId;
    
    @Column(name = "analysis_type", nullable = false, length = 50)
    private String analysisType;
    
    @Column(name = "risk_score", precision = 3, scale = 2)
    private BigDecimal riskScore;
    
    @Column(name = "anomaly_detected")
    private Boolean anomalyDetected = false;
    
    @Column(columnDefinition = "TEXT")
    private String details;
    
    @Column(columnDefinition = "TEXT")
    private String recommendation;
    
    @CreationTimestamp
    @Column(name = "analyzed_at", updatable = false)
    private LocalDateTime analyzedAt;
}
