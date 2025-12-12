package org.delcom.app.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.delcom.app.entities.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DestinationRepository extends JpaRepository<Destination, UUID> {

    // Pencarian Keyword
    @Query("SELECT d FROM Destination d WHERE (LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(d.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(d.location) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND d.userId = :userId ORDER BY d.createdAt DESC")
    List<Destination> findByKeyword(UUID userId, String keyword);

    // Ambil Semua Data User
    @Query("SELECT d FROM Destination d WHERE d.userId = :userId ORDER BY d.createdAt DESC")
    List<Destination> findAllByUserId(UUID userId);

    // Ambil Detail Data
    @Query("SELECT d FROM Destination d WHERE d.id = :id AND d.userId = :userId ORDER BY d.createdAt DESC")
    Optional<Destination> findByUserIdAndId(UUID userId, UUID id);

    // Hitung jumlah destinasi per kategori untuk 1 user
    @Query("SELECT d.category, COUNT(d) " +
           "FROM Destination d " +
           "WHERE d.userId = :userId " +
           "GROUP BY d.category " +
           "ORDER BY d.category")
    List<Object[]> countByCategory(UUID userId);
}
