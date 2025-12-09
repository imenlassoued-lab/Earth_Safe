package com.earthsafe.analysisservice.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AnalyzeSensorDataRequest", propOrder = {
    "sensorId", "dataPoints", "analysisType"
})
public class AnalyzeSensorDataRequest {
    
    @XmlElement(required = true)
    private Integer sensorId;
    
    @XmlElement
    private List<DataPoint> dataPoints;
    
    @XmlElement(required = true)
    private String analysisType;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class DataPoint {
        @XmlElement(required = true)
        private Double value;
        
        @XmlElement(required = true)
        private String timestamp;
    }
}
