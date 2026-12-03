package com.algohub.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Patient model used in the Emergency Room Priority Queue (Min-Heap).
 * Priority: 1=CRITICAL, 2=HIGH, 3=MEDIUM, 4=LOW
 */
public class Patient implements Comparable<Patient> {

    private static int idCounter = 1000;

    private final int    id;
    private final String name;
    private final int    age;
    private final int    priority;   // lower = more urgent
    private final String condition;
    private final String arrivalTime;

    public Patient(String name, int age, int priority, String condition) {
        this.id          = idCounter++;
        this.name        = name;
        this.age         = age;
        this.priority    = priority;
        this.condition   = condition;
        this.arrivalTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    @Override
    public int compareTo(Patient other) {
        return Integer.compare(this.priority, other.priority);
    }

    public String getPriorityLabel() {
        return switch (priority) {
            case 1  -> "CRITICAL";
            case 2  -> "HIGH";
            case 3  -> "MEDIUM";
            default -> "LOW";
        };
    }

    public int    getId()          { return id; }
    public String getName()        { return name; }
    public int    getAge()         { return age; }
    public int    getPriority()    { return priority; }
    public String getCondition()   { return condition; }
    public String getArrivalTime() { return arrivalTime; }

    @Override
    public String toString() {
        return String.format("#%d %-15s Age:%-3d %-8s  %s  [%s]",
                id, name, age, getPriorityLabel(), condition, arrivalTime);
    }
}
