package com.earthsafe.analysisservice.soap;

import com.earthsafe.analysisservice.model.AnalysisResult;
import com.earthsafe.analysisservice.repository.AnalysisResultRepository;
import jakarta.jws.WebService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@WebService(
    serviceName = "AnalysisService",
    portName = "AnalysisPort",
    targetNamespace = "http://earthsafe.com/analysis",
    endpointInterface = "com.earthsafe.analysisservice.soap.AnalysisWebService"
)
@RequiredArgsConstructor
public class AnalysisWebServiceImpl implements AnalysisWebService {
    
    private final AnalysisResultRepository analysisResultRepository;
    
    @Override
    public AnalyzeSensorDataResponse analyzeSensorData(AnalyzeSensorDataRequest request) {
        try {
            // Perform analysis logic
            double avgValue = 0.0;
            if (request.getDataPoints() != null && !request.getDataPoints().isEmpty()) {
                avgValue = request.getDataPoints().stream()
                        .mapToDouble(AnalyzeSensorDataRequest.DataPoint::getValue)
                        .average()
                        .orElse(0.0);
            }
            
            // Calculate risk score (simplified logic)
            double riskScore = calculateRiskScore(avgValue);
            boolean anomalyDetected = riskScore > 0.7;
            
            String recommendation = generateRecommendation(riskScore);
            
            // Save to database
            AnalysisResult result = new AnalysisResult();
            result.setSensorId(request.getSensorId());
            result.setAnalysisType(request.getAnalysisType());
            result.setRiskScore(BigDecimal.valueOf(riskScore));
            result.setAnomalyDetected(anomalyDetected);
            result.setRecommendation(recommendation);
            result.setDetails("Average value: " + avgValue);
            
            AnalysisResult saved = analysisResultRepository.save(result);
            
            // Return response
            return new AnalyzeSensorDataResponse(
                    saved.getId(),
                    riskScore,
                    anomalyDetected,
                    recommendation
            );
        } catch (Exception e) {
            throw new RuntimeException("Analysis failed: " + e.getMessage());
        }
    }
    
    @Override
    public GetRiskScoreResponse getRiskScore(GetRiskScoreRequest request) {
        try {
            // Get recent analysis results for the sensor
            List<AnalysisResult> recentAnalyses = analysisResultRepository.findBySensorId(request.getSensorId());
            
            double riskScore = 0.0;
            if (!recentAnalyses.isEmpty()) {
                riskScore = recentAnalyses.stream()
                        .map(AnalysisResult::getRiskScore)
                        .mapToDouble(BigDecimal::doubleValue)
                        .average()
                        .orElse(0.0);
            } else {
                riskScore = 0.5; // Default if no data
            }
            
            String riskLevel = determineRiskLevel(riskScore);
            
            return new GetRiskScoreResponse(
                    request.getSensorId(),
                    riskScore,
                    riskLevel
            );
        } catch (Exception e) {
            throw new RuntimeException("Risk score calculation failed: " + e.getMessage());
        }
    }
    
    private double calculateRiskScore(double value) {
        // Simplified risk calculation
        // Adjust thresholds based on sensor type in real implementation
        if (value < 20) return 0.2;
        if (value < 25) return 0.3;
        if (value < 30) return 0.5;
        if (value < 35) return 0.7;
        if (value < 40) return 0.85;
        return 0.95;
    }
    
    private String determineRiskLevel(double riskScore) {
        if (riskScore < 0.3) return "LOW";
        if (riskScore < 0.6) return "MEDIUM";
        if (riskScore < 0.8) return "HIGH";
        return "CRITICAL";
    }
    
    private String generateRecommendation(double riskScore) {
        if (riskScore < 0.3) {
            return "Conditions are normal. Continue monitoring.";
        } else if (riskScore < 0.6) {
            return "Elevated levels detected. Increased monitoring recommended.";
        } else if (riskScore < 0.8) {
            return "High risk detected. Alert relevant personnel and prepare response.";
        } else {
            return "CRITICAL: Immediate action required. Initiate emergency protocols.";
        }
    }
}
