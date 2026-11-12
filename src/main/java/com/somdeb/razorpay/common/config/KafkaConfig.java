package com.somdeb.razorpay.common.config;

import com.somdeb.razorpay.common.enums.EventAggregateType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "app.kafka")
@Setter
@Getter
public class KafkaConfig {

    private Map<String , String> topics = new HashMap<>();

    public String getTopic(EventAggregateType aggregateType) {
        String topic = topics.get(aggregateType.name().toLowerCase());
        if(topic==null) {
            throw new IllegalStateException("No topic configured for aggregate type: "+aggregateType);
        }
        return topic;
    }
}
