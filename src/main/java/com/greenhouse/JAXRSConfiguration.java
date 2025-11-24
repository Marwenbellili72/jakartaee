// src/main/java/com/greenhouse/config/JAXRSConfiguration.java
package com.greenhouse;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/api")
public class JAXRSConfiguration extends Application {
    // JAX-RS application configuration
}