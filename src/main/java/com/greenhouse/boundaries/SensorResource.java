package com.greenhouse.boundaries;

import com.greenhouse.controllers.repositories.SensorRepository;
import com.greenhouse.entities.Sensor;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Sensors", description = "IoT Sensors Management")
public class SensorResource {

    @Inject
    private SensorRepository sensorRepository;

    // -------------------------------------------------------------------------
    // GET ALL
    // -------------------------------------------------------------------------
    @GET
    @Operation(summary = "Get all sensors", description = "Retrieve all sensor readings")
    public List<Sensor> getAllSensors() {
        return sensorRepository.findAll()
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // GET BY ID
    // -------------------------------------------------------------------------
    @GET
    @Path("/{id}")
    @Operation(summary = "Get sensor by ID", description = "Retrieve a specific sensor by its ID")
    public Response getSensorById(@PathParam("id") String id) {
        Optional<Sensor> sensor = sensorRepository.findById(id);
        if (sensor.isPresent()) {
            return Response.ok(sensor.get()).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("Sensor not found with id: " + id)
                .build();
    }

    // -------------------------------------------------------------------------
    // GET BY TYPE
    // -------------------------------------------------------------------------
    @GET
    @Path("/type/{type}")
    @Operation(summary = "Get sensors by type", description = "Retrieve all sensors of a specific type")
    public List<Sensor> getSensorsByType(@PathParam("type") String type) {
        return sensorRepository.findByType(type)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // GET LATEST FOR EACH TYPE (No repository method → fetch manually)
    // -------------------------------------------------------------------------
    @GET
    @Path("/latest")
    @Operation(summary = "Get latest sensors", description = "Retrieve the latest reading for each sensor type")
    public List<Sensor> getLatestSensors() {

        return List.of("gas", "soil_moisture", "ldr", "ph", "tank_level")
                .stream()
                .map(type -> sensorRepository
                        .findByType(type)
                        .max((a, b) -> a.getMeasurementTime().compareTo(b.getMeasurementTime()))
                        .orElse(null))
                .filter(s -> s != null)
                .collect(Collectors.toList());
    }
}
