package com.earthsafe.analysisservice.config;

import com.earthsafe.analysisservice.soap.AnalysisWebServiceImpl;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WebServiceConfig {
    
    @Bean
    public Endpoint endpoint(Bus bus, AnalysisWebServiceImpl analysisWebService) {
        EndpointImpl endpoint = new EndpointImpl(bus, analysisWebService);
        endpoint.publish("/analysis");
        return endpoint;
    }
}
