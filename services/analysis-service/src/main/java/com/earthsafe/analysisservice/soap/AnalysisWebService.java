package com.earthsafe.analysisservice.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

@WebService(targetNamespace = "http://earthsafe.com/analysis")
public interface AnalysisWebService {
    
    @WebMethod(operationName = "analyzeSensorData")
    AnalyzeSensorDataResponse analyzeSensorData(
            @WebParam(name = "request") AnalyzeSensorDataRequest request
    );
    
    @WebMethod(operationName = "getRiskScore")
    GetRiskScoreResponse getRiskScore(
            @WebParam(name = "request") GetRiskScoreRequest request
    );
}
