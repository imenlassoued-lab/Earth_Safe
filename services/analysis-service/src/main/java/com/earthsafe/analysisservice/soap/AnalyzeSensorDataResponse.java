package com.earthsafe.analysisservice.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AnalyzeSensorDataResponse", propOrder = {
    "analysisId", "riskScore", "anomalyDetected", "recommendation"
})
public class AnalyzeSensorDataResponse {
    
    @XmlElement(required = true)
    private Long analysisId;
    
    @XmlElement(required = true)
    private Double riskScore;
    
    @XmlElement(required = true)
    private Boolean anomalyDetected;
    
    @XmlElement
    private String recommendation;
}
