package com.webdev2.dto;

public class ResourceResponseDTO {
    private Long id;
    private String name;
    private String description;

    // Constructors, Getters, and Setters
    public ResourceResponseDTO() {}

    public ResourceResponseDTO(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}