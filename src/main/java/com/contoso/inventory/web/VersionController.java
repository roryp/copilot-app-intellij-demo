package com.contoso.inventory.web;

import org.springframework.boot.SpringBootVersion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/** Shows what the app runs on, so the audience can see the upgrade land. */
@RestController
public class VersionController {

    @GetMapping("/api/version")
    public Map<String, String> version() {
        Map<String, String> v = new LinkedHashMap<>();
        v.put("java", System.getProperty("java.version"));
        v.put("springBoot", SpringBootVersion.getVersion());
        return v;
    }
}
