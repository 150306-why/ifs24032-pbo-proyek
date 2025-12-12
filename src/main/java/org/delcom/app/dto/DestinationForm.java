package org.delcom.app.dto;

import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

public class DestinationForm {

    private UUID id;

    private String name;

    private String description;

    private String location;

    private String category;

    private Double rating;

    // Tipe data khusus untuk menangani upload file dari form HTML
    private MultipartFile image;

    // Constructor
    public DestinationForm() {
    }

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public MultipartFile getImage() {
        return image;
    }

    public void setImage(MultipartFile image) {
        this.image = image;
    }
}