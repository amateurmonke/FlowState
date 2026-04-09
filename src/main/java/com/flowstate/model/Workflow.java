package com.flowstate.model;

import jakarta.persistence.*;

/**
 * JPA entity representing a workflow stored in MySQL.
 *
 * The entire pipeline definition (input + steps + dependencies) is stored as
 * a JSON string in the {@code definition} column. At execution time the
 * service parses it into {@link StepDefinition} objects.
 *
 * GRASP Creator: Workflow owns its definition data.
 */
@Entity
@Table(name = "workflows")
public class Workflow {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "LONGTEXT")
    private String definition;

    protected Workflow() {}

    public Workflow(String id, String name, String definition) {
        this.id = id;
        this.name = name;
        this.definition = definition;
    }

    public String getId()           { return id; }
    public String getName()         { return name; }
    public String getDefinition()   { return definition; }

    public void setDefinition(String definition) { this.definition = definition; }
}
