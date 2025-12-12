package org.delcom.app.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DestinationTests {

    @Test
    @DisplayName("Membuat instance dari kelas Destination")
    void testMembuatInstanceDestination() {

        // Skenario 1: Destination dengan Constructor Lengkap
        {
            UUID userId = UUID.randomUUID();
            Destination destination = new Destination(
                    userId,
                    "Gunung",
                    "Pemandangan indah",
                    "Karo",
                    "Pegunungan",
                    4.5,
                    "images/gunung.jpg"
            );

            assertEquals(userId, destination.getUserId());
            assertEquals("Gunung", destination.getName());
            assertEquals("Pemandangan indah", destination.getDescription());
            assertEquals("Karo", destination.getLocation());
            assertEquals("Pegunungan", destination.getCategory());
            assertEquals(4.5, destination.getRating());
            assertEquals("images/gunung.jpg", destination.getImagePath());
        }

        // Skenario 2: Destination dengan nilai default (constructor kosong)
        {
            Destination destination = new Destination();

            assertNull(destination.getId());
            assertNull(destination.getUserId());
            assertNull(destination.getName());
            assertNull(destination.getDescription());
            assertNull(destination.getLocation());
            assertNull(destination.getCategory());
            assertNull(destination.getRating());
            assertNull(destination.getImagePath());
            assertNull(destination.getCreatedAt());
            assertNull(destination.getUpdatedAt());
        }

        // Skenario 3: Destination dengan Setter + simulasi @PrePersist & @PreUpdate
        {
            Destination destination = new Destination();

            UUID generatedId = UUID.randomUUID();
            UUID generatedUserId = UUID.randomUUID();

            destination.setId(generatedId);
            destination.setUserId(generatedUserId);
            destination.setName("Pantai");
            destination.setDescription("Pantai berpasir putih");
            destination.setLocation("Bali");
            destination.setCategory("Pantai");
            destination.setRating(4.8);
            destination.setImagePath("images/pantai.jpg");

            // Simulasi lifecycle JPA
            destination.onCreate();
            LocalDateTime createdAt = destination.getCreatedAt();
            LocalDateTime updatedAtAfterCreate = destination.getUpdatedAt();

            destination.onUpdate();
            LocalDateTime updatedAtAfterUpdate = destination.getUpdatedAt();

            assertEquals(generatedId, destination.getId());
            assertEquals(generatedUserId, destination.getUserId());
            assertEquals("Pantai", destination.getName());
            assertEquals("Pantai berpasir putih", destination.getDescription());
            assertEquals("Bali", destination.getLocation());
            assertEquals("Pantai", destination.getCategory());
            assertEquals(4.8, destination.getRating());
            assertEquals("images/pantai.jpg", destination.getImagePath());

            assertNotNull(createdAt);
            assertNotNull(updatedAtAfterCreate);
            assertNotNull(updatedAtAfterUpdate);
        }
    }
}
