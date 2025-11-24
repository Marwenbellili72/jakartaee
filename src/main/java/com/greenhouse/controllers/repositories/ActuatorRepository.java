package com.greenhouse.controllers.repositories;

import com.greenhouse.entities.Actuator;
import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Repository;

import java.util.Optional;
import java.util.stream.Stream;

@Repository
public interface ActuatorRepository extends CrudRepository<Actuator, String> {

    @Override
    Optional<Actuator> findById(String id);

    @Override
    Stream<Actuator> findAll();

    Stream<Actuator> findByType(String type);
}
