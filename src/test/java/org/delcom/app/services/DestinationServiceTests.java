package org.delcom.app.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.delcom.app.dto.DestinationForm;
import org.delcom.app.entities.Destination;
import org.delcom.app.entities.User;
import org.delcom.app.repositories.DestinationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
class DestinationServiceTests {

    @Mock
    private DestinationRepository destinationRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private DestinationService destinationService;

    private User mockUser(UUID userId) {
        User u = new User();
        u.setId(userId);
        return u;
    }

    private DestinationForm baseForm() {
        DestinationForm form = new DestinationForm();
        form.setName("Gunung");
        form.setDescription("Indah");
        form.setLocation("Karo");
        form.setCategory("Pegunungan");
        form.setRating(4.5);
        return form;
    }

    @Test
    void addDestination_withoutImage() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID destId = UUID.randomUUID();

        User user = mockUser(userId);
        DestinationForm form = baseForm();
        form.setImage(null);

        Destination saved = new Destination();
        saved.setId(destId);
        saved.setUserId(userId);

        when(destinationRepository.save(any(Destination.class)))
                .thenReturn(saved);

        Destination created = destinationService.addDestination(user, form);

        assertNotNull(created);
        assertEquals(userId, created.getUserId());
        verify(destinationRepository, times(1)).save(any(Destination.class));
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void addDestination_withEmptyImage_doesNotStoreFile() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID destId = UUID.randomUUID();

        User user = mockUser(userId);
        DestinationForm form = baseForm();

        MultipartFile image = mock(MultipartFile.class);
        when(image.isEmpty()).thenReturn(true); // image != null, isEmpty() == true
        form.setImage(image);

        Destination saved = new Destination();
        saved.setId(destId);
        saved.setUserId(userId);

        when(destinationRepository.save(any(Destination.class)))
                .thenReturn(saved);

        Destination created = destinationService.addDestination(user, form);

        assertNotNull(created);
        assertEquals(userId, created.getUserId());
        assertNull(created.getImagePath());
        verify(fileStorageService, never()).storeFile(any(), any());
        verify(destinationRepository, times(1)).save(any(Destination.class));
    }

    @Test
    void addDestination_withImage() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID destId = UUID.randomUUID();

        User user = mockUser(userId);
        DestinationForm form = baseForm();

        MultipartFile image = mock(MultipartFile.class);
        when(image.isEmpty()).thenReturn(false);
        form.setImage(image);

        Destination firstSave = new Destination();
        firstSave.setId(destId);
        firstSave.setUserId(userId);

        when(destinationRepository.save(any(Destination.class)))
                .thenReturn(firstSave);

        when(fileStorageService.storeFile(image, destId))
                .thenReturn("stored-foto.jpg");

        Destination secondSave = new Destination();
        secondSave.setId(destId);
        secondSave.setUserId(userId);
        secondSave.setImagePath("stored-foto.jpg");
        when(destinationRepository.save(firstSave)).thenReturn(secondSave);

        Destination created = destinationService.addDestination(user, form);

        assertNotNull(created);
        assertEquals("stored-foto.jpg", created.getImagePath());
        verify(fileStorageService, times(1)).storeFile(image, destId);
        verify(destinationRepository, times(2)).save(any(Destination.class));
    }

    @Test
    void getAllDestinations_withoutSearch_usesFindAllByUserId() {
        UUID userId = UUID.randomUUID();
        Destination dest = new Destination();
        dest.setId(UUID.randomUUID());

        when(destinationRepository.findAllByUserId(userId))
                .thenReturn(List.of(dest));

        List<Destination> result = destinationService.getAllDestinations(userId, null);

        assertEquals(1, result.size());
        assertEquals(dest.getId(), result.get(0).getId());
    }

    @Test
    void getAllDestinations_withSearch_usesFindByKeyword() {
        UUID userId = UUID.randomUUID();
        Destination dest = new Destination();
        dest.setName("Gunung");

        when(destinationRepository.findByKeyword(userId, "gunung"))
                .thenReturn(List.of(dest));

        List<Destination> result = destinationService.getAllDestinations(userId, "gunung");

        assertEquals(1, result.size());
        assertEquals("Gunung", result.get(0).getName());
    }

    @Test
    void getAllDestinations_blankSearch_treatedAsNoSearch() {
        UUID userId = UUID.randomUUID();
        Destination dest = new Destination();

        when(destinationRepository.findAllByUserId(userId))
                .thenReturn(List.of(dest));

        List<Destination> result = destinationService.getAllDestinations(userId, "   ");

        assertEquals(1, result.size());
        verify(destinationRepository, times(1)).findAllByUserId(userId);
        verify(destinationRepository, never()).findByKeyword(any(), anyString());
    }

    @Test
    void getDestination_byUserIdAndId() {
        UUID userId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        UUID otherId = UUID.randomUUID();

        Destination dest = new Destination();
        dest.setId(id);

        when(destinationRepository.findByUserIdAndId(eq(userId), eq(id)))
                .thenReturn(Optional.of(dest));
        when(destinationRepository.findByUserIdAndId(eq(userId), eq(otherId)))
            .thenReturn(Optional.empty());

        Destination found = destinationService.getDestination(userId, id);
        assertNotNull(found);
        assertEquals(id, found.getId());

        Destination notFound = destinationService.getDestination(userId, otherId);
        assertNull(notFound);
    }

    @Test
    void getDestination_byId() {
        UUID id = UUID.randomUUID();
        UUID otherId = UUID.randomUUID();

        Destination dest = new Destination();
        dest.setId(id);

        when(destinationRepository.findById(eq(id))).thenReturn(Optional.of(dest));
        when(destinationRepository.findById(eq(otherId))).thenReturn(Optional.empty());

        Destination found = destinationService.getDestination(id);
        assertNotNull(found);
        assertEquals(id, found.getId());

        Destination notFound = destinationService.getDestination(otherId);
        assertNull(notFound);
    }

    @Test
    void updateDestination_notFound_returnsNull() throws Exception {
        UUID id = UUID.randomUUID();
        when(destinationRepository.findById(id)).thenReturn(Optional.empty());

        DestinationForm form = baseForm();
        Destination updated = destinationService.updateDestination(id, form);

        assertNull(updated);
    }

    @Test
    void updateDestination_withoutImage_updatesFieldsOnly() throws Exception {
        UUID id = UUID.randomUUID();
        Destination existing = new Destination();
        existing.setId(id);

        when(destinationRepository.findById(id)).thenReturn(Optional.of(existing));
        when(destinationRepository.save(any(Destination.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        DestinationForm form = baseForm();
        form.setImage(null);

        Destination updated = destinationService.updateDestination(id, form);

        assertNotNull(updated);
        assertEquals("Gunung", updated.getName());
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void updateDestination_withEmptyImage_doesNotStoreFile() throws Exception {
        UUID id = UUID.randomUUID();
        Destination existing = new Destination();
        existing.setId(id);

        when(destinationRepository.findById(id)).thenReturn(Optional.of(existing));
        when(destinationRepository.save(any(Destination.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        MultipartFile image = mock(MultipartFile.class);
        when(image.isEmpty()).thenReturn(true); // image != null, isEmpty() == true

        DestinationForm form = baseForm();
        form.setImage(image);

        Destination updated = destinationService.updateDestination(id, form);

        assertNotNull(updated);
        assertNull(updated.getImagePath());
        verify(fileStorageService, never()).storeFile(any(), any());
    }

    @Test
    void updateDestination_withImage_updatesAndStoresFile() throws Exception {
        UUID id = UUID.randomUUID();
        Destination existing = new Destination();
        existing.setId(id);

        when(destinationRepository.findById(id)).thenReturn(Optional.of(existing));
        when(destinationRepository.save(any(Destination.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        MultipartFile image = mock(MultipartFile.class);
        when(image.isEmpty()).thenReturn(false);
        when(fileStorageService.storeFile(image, id)).thenReturn("new.jpg");

        DestinationForm form = baseForm();
        form.setImage(image);

        Destination updated = destinationService.updateDestination(id, form);

        assertNotNull(updated);
        assertEquals("new.jpg", updated.getImagePath());
        verify(fileStorageService, times(1)).storeFile(image, id);
    }

    @Test
    void deleteDestination_successAndFail() {
        UUID id = UUID.randomUUID();
        UUID missing = UUID.randomUUID();

        when(destinationRepository.existsById(id)).thenReturn(true);
        when(destinationRepository.existsById(missing)).thenReturn(false);

        assertTrue(destinationService.deleteDestination(id));
        verify(destinationRepository).deleteById(id);

        assertFalse(destinationService.deleteDestination(missing));
    }

    @Test
    void getCategoryStats_buildsMapFromRows() {
        UUID userId = UUID.randomUUID();
        Object[] row1 = new Object[] { "Gunung", 2L };
        Object[] row2 = new Object[] { "Pantai", 3L };

        when(destinationRepository.countByCategory(userId))
                .thenReturn(List.of(row1, row2));

        Map<String, Long> stats = destinationService.getCategoryStats(userId);

        assertEquals(2, stats.size());
        assertEquals(2L, stats.get("Gunung"));
        assertEquals(3L, stats.get("Pantai"));
    }
}
