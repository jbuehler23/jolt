package com.example;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/api")
public class GreetingResource {

    @GET
    @Path("/hello")
    @Produces(MediaType.APPLICATION_JSON)
    public HelloResponse hello(@QueryParam("name") String name) {
        if (name == null || name.isEmpty()) {
            name = "World";
        }
        return new HelloResponse("Hello, " + name + " from Quarkus!");
    }

    @GET
    @Path("/health")
    @Produces(MediaType.APPLICATION_JSON)
    public HealthResponse health() {
        return new HealthResponse("UP", System.currentTimeMillis());
    }

    public record HelloResponse(String message) {}
    public record HealthResponse(String status, long timestamp) {}
}
