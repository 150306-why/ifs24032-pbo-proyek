package org.delcom.app.services;

import org.delcom.app.dto.DestinationForm;
import org.delcom.app.entities.Destination;
import org.delcom.app.entities.User;
import org.delcom.app.repositories.DestinationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DestinationService {

    private final DestinationRepository destinationRepository;
    private final FileStorageService fileStorageService;

    public DestinationService(DestinationRepository destinationRepository,
                              FileStorageService fileStorageService) {
        this.destinationRepository = destinationRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public Destination addDestination(User user, DestinationForm form) throws IOException {
        Destination dest = new Destination();
        dest.setUserId(user.getId());
        dest.setName(form.getName());
        dest.setDescription(form.getDescription());
        dest.setLocation(form.getLocation());
        dest.setCategory(form.getCategory());
        dest.setRating(form.getRating());

        // simpan dulu tanpa gambar supaya dapat ID
        Destination saved = destinationRepository.save(dest);

        MultipartFile img = form.getImage();
        if (img != null) {                    // cabang 1: image null / tidak null
            if (!img.isEmpty()) {             // cabang 2: image empty / tidak empty
                String filename = fileStorageService.storeFile(img, saved.getId());
                saved.setImagePath(filename);
                saved = destinationRepository.save(saved);
            }
        }

        return saved;
    }

    public List<Destination> getAllDestinations(UUID userId, String search) {
        if (search == null) {                 // cabang: search null
            return destinationRepository.findAllByUserId(userId);
        }

        String trimmed = search.trim();
        if (trimmed.isEmpty()) {              // cabang: search blank
            return destinationRepository.findAllByUserId(userId);
        }

        return destinationRepository.findByKeyword(userId, trimmed); // cabang: ada keyword
    }

    public Destination getDestination(UUID userId, UUID id) {
        return destinationRepository.findByUserIdAndId(userId, id).orElse(null);
    }

    public Destination getDestination(UUID id) {
        return destinationRepository.findById(id).orElse(null);
    }

    @Transactional
    public Destination updateDestination(UUID id, DestinationForm form) throws IOException {
        Destination dest = destinationRepository.findById(id).orElse(null);
        if (dest == null) {                   // cabang: data tidak ada
            return null;
        }

        dest.setName(form.getName());
        dest.setDescription(form.getDescription());
        dest.setLocation(form.getLocation());
        dest.setCategory(form.getCategory());
        dest.setRating(form.getRating());

        MultipartFile img = form.getImage();
        if (img != null) {                    // cabang: image null / tidak null
            if (!img.isEmpty()) {             // cabang: image empty / tidak empty
                String filename = fileStorageService.storeFile(img, id);
                dest.setImagePath(filename);
            }
        }

        return destinationRepository.save(dest);
    }

    @Transactional
    public boolean deleteDestination(UUID id) {
        if (!destinationRepository.existsById(id)) {  // cabang: tidak ada / ada
            return false;
        }
        destinationRepository.deleteById(id);
        return true;
    }

    public Map<String, Long> getCategoryStats(UUID userId) {
        List<Object[]> rows = destinationRepository.countByCategory(userId);
        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : rows) {
            String category = (String) row[0];
            Long count = (Long) row[1];
            result.put(category, count);
        }
        return result;
    }
}
