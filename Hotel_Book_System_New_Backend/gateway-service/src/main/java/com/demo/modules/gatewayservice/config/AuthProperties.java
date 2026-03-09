package com.demo.modules.gatewayservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "hbs.auth")
public class AuthProperties {
    private List<String> excludePaths = new ArrayList<>();
    private List<String> includePaths = new ArrayList<>();
}
