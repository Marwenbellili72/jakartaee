package com.greenhouse.controllers.repositories;

import com.greenhouse.entities.Sensor;
import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Repository;

import java.util.Optional;
import java.util.stream.Stream;

@Repository
public interface SensorRepository extends CrudRepository<Sensor, String> {

    @Override
    Optional<Sensor> findById(String id);

    @Override
    Stream<Sensor> findAll();

    Stream<Sensor> findByType(String type);
}
