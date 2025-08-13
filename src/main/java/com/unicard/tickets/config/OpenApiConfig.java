package com.unicard.tickets.config;

import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.info.Info;

import javax.ws.rs.core.Application;

@OpenAPIDefinition(
        info = @Info(
                title = "Unicard Ticketing API",
                version = "1.0.0",
                description = "Lightweight ticketing backend"
        )
)
public class OpenApiConfig extends Application { }
