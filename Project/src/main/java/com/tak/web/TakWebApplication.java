package com.tak.web;

import com.tak.web.config.PropSphereProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import java.awt.GraphicsEnvironment;

@SpringBootApplication
public class TakWebApplication {

    private final PropSphereProperties properties;

    public TakWebApplication(PropSphereProperties properties) {
        this.properties = properties;
    }

    public static void main(String[] args) {
        SpringApplication.run(TakWebApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        String url = "http://localhost:8081/";
        System.out.println("\n============================================================");
        System.out.println("   🌐 PropSphere Global PropTech Platform is ready!");
        System.out.println("   👉 URL: " + url);
        System.out.println("============================================================\n");

        try {
            boolean isHeadless = GraphicsEnvironment.isHeadless();
            boolean isWindows = System.getProperty("os.name", "").toLowerCase().contains("win");
            boolean autoLaunchDisabled = "true".equalsIgnoreCase(System.getenv("DISABLE_AUTO_LAUNCH"));

            if (properties.isAutoLaunchEnabled() && !isHeadless && isWindows && !autoLaunchDisabled) {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            }
        } catch (Exception ignored) {
            // Guarded: never throws on headless Linux/Docker environments
        }
    }
}
