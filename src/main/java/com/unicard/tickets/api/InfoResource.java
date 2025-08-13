package com.unicard.tickets.api;

import com.unicard.tickets.infra.AppInfo;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.InputStream;
import java.util.Map;

@Path("/info")
@Produces(MediaType.APPLICATION_JSON)
public class InfoResource {

    @Inject com.unicard.tickets.infra.AppInfo app;

    @GET
    public Map<String,Object> get() {
        String name = "unicard-backend";
        String version = "dev";
        String buildTime = null;

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("META-INF/MANIFEST.MF")) {
            if (is != null) {
                java.util.jar.Manifest mf = new java.util.jar.Manifest(is);
                java.util.jar.Attributes a = mf.getMainAttributes();
                if (a.getValue("Implementation-Title") != null) name = a.getValue("Implementation-Title");
                if (a.getValue("Implementation-Version") != null) version = a.getValue("Implementation-Version");
                buildTime = a.getValue("Build-Time");
            }
        } catch (Exception ignored) { }

        java.time.Instant started = app.getStartedAt();
        long uptimeSec = java.time.Duration.between(started, java.time.Instant.now()).getSeconds();

        Map<String,Object> m = new java.util.LinkedHashMap<>();
        m.put("name", name);
        m.put("version", version);
        m.put("buildTime", buildTime);
        m.put("startedAt", started.toString());
        m.put("uptimeSeconds", uptimeSec);
        return m;
    }
}

