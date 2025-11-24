package com.greenhouse.entities;

import jakarta.json.bind.annotation.JsonbDateFormat;
import jakarta.nosql.Column;
import jakarta.nosql.Entity;
import jakarta.nosql.Id;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class Actuator {

    @Id
    private String id;

    @Column
    private String type;

    @Column
    private String state;

    @Column
    private double value;

    @Column("last_command")
    private String lastCommand;

    @Column
    @JsonbDateFormat("yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    // Constructors
    public Actuator() {}

    public Actuator(String id, String type, String state, double value, String lastCommand, LocalDateTime timestamp) {
        this.id = id;
        this.type = type;
        this.state = state;
        this.value = value;
        this.lastCommand = lastCommand;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public String getLastCommand() { return lastCommand; }
    public void setLastCommand(String lastCommand) { this.lastCommand = lastCommand; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Actuator actuator = (Actuator) o;
        return Objects.equals(id, actuator.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Actuator{" +
                "id='" + id + '\'' +
                ", type='" + type + '\'' +
                ", state='" + state + '\'' +
                ", value=" + value +
                ", lastCommand='" + lastCommand + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}