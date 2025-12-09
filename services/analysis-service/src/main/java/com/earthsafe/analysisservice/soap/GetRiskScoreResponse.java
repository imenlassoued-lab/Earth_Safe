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
@XmlType(name = "GetRiskScoreResponse", propOrder = {
    "sensorId", "riskScore", "riskLevel"
})
public class GetRiskScoreResponse {
    
    @XmlElement(required = true)
    private Integer sensorId;
    
    @XmlElement(required = true)
    private Double riskScore;
    
    @XmlElement(required = true)
    private String riskLevel; // LOW, MEDIUM, HIGH, CRITICAL
}
