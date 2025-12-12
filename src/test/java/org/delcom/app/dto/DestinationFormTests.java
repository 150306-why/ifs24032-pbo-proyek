package org.delcom.app.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

class DestinationFormTests {

    @Test
    @DisplayName("Test Constructor Default")
    void testDefaultConstructor() {
        DestinationForm form = new DestinationForm();

        // Semua field harus null di awal
        assertNull(form.getId());
        assertNull(form.getName());
        assertNull(form.getDescription());
        assertNull(form.getLocation());
        assertNull(form.getCategory());
        assertNull(form.getRating());
        assertNull(form.getImage());
    }

    @Test
    @DisplayName("Test Getters and Setters")
    void testGettersSetters() {
        UUID id = UUID.randomUUID();
        String name = "Gunung";
        String description = "Destinasi pegunungan yang indah";
        String location = "Karo";
        String category = "Pegunungan";
        Double rating = 4.5;

        MultipartFile image = new MockMultipartFile(
                "image",
                "foto.jpg",
                "image/jpeg",
                new byte[]{1, 2, 3}
        );

        DestinationForm form = new DestinationForm();

        form.setId(id);
        form.setName(name);
        form.setDescription(description);
        form.setLocation(location);
        form.setCategory(category);
        form.setRating(rating);
        form.setImage(image);

        assertEquals(id, form.getId());
        assertEquals(name, form.getName());
        assertEquals(description, form.getDescription());
        assertEquals(location, form.getLocation());
        assertEquals(category, form.getCategory());
        assertEquals(rating, form.getRating());
        assertEquals(image, form.getImage());
    }
}
