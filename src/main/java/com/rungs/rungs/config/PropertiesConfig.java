package com.rungs.rungs.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({ StorageProperties.class, UploadPolicyProperties.class, DevIdentityProperties.class })
public class PropertiesConfig {
}
