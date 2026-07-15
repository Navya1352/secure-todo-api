package com.example.securetodo.model;
import jakarta.persistence.*;

@Entity
public class ToDo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private boolean completed;
    // @ManyToOne = "many Todos can belong to one User"
    // This is how we know WHO owns each todo.
    @ManyToOne
    @JoinColumn(name = "owner_id") // creates a foreign key column "owner_id" in the todo table
    private User owner;

    public ToDo() {}

    public ToDo(String title, String description, boolean completed, User owner) {
        this.title = title;
        this.description = description;
        this.completed = completed;
        this.owner = owner;
    }
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
    
}
