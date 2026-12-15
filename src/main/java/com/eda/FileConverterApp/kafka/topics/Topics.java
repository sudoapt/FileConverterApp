package com.eda.FileConverterApp.kafka.topics;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;

public class Topics {

    @Bean
    NewTopic rawFileS3Locations(){
        return TopicBuilder.name("rawFileS3Locations")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    NewTopic cookedFileS3Locations() {
        return TopicBuilder.name("cookedFileS3Locations")
                .partitions(1)
                .replicas(1)
                .build();
    }
}
