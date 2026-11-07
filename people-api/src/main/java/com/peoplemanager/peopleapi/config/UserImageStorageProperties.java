package com.peoplemanager.peopleapi.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.user-images")
public class UserImageStorageProperties {

    private Path directory = Path.of("./data/user-images");
}
