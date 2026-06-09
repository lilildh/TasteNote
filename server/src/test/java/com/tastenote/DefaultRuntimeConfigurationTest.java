package com.tastenote;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultRuntimeConfigurationTest {
    @Test
    void defaultRuntimeUsesExternalInfrastructure() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yml"));
        Properties properties = yaml.getObject();

        assertThat(properties)
                .containsEntry("tastenote.cache.mode", "redis")
                .containsEntry("tastenote.events.mode", "rabbit")
                .containsEntry("tastenote.storage.mode", "minio");
    }
}
