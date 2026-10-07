package com.somdeb.razorpay.payment.simulator;

import com.somdeb.razorpay.common.enums.ChaosMode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "payment.simulator")
public class SimulatorConfig {

    private Integer pollIntervalMs;
    private ChaosMode chaosMode;
    private Map<String, methodSimulatorConfig> methods;

    @Getter
    @Setter
    public static class methodSimulatorConfig {
        private Integer successRate;
        private Integer failureRate;
        private Integer timeoutRate;
    }

}
