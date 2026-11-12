package com.bibliotech.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "students")
public class StudentEntity {

    @Id
    private Long id;
    private String name;
    private boolean suspended;

    protected StudentEntity() {
    }

    public StudentEntity(Long id, String name, boolean suspended) {
        this.id = id;
        this.name = name;
        this.suspended = suspended;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isSuspended() {
        return suspended;
    }
}
