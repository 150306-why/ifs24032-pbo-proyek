package org.delcom.app.controllers;

import org.springframework.web.multipart.MultipartFile;
import org.delcom.app.configs.AuthContext;
import org.delcom.app.dto.DestinationForm;
import org.delcom.app.entities.Destination;
import org.delcom.app.entities.User;
import org.delcom.app.services.DestinationService;
import org.delcom.app.views.DestinationView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DestinationControllerTests {

    @Mock
    private DestinationService destinationService;

    @Mock
    private AuthContext authContext;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private DestinationController destinationController;

    private User mockUser;
    private UUID userId;
    private UUID destId;
    private Destination mockDestination;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        destId = UUID.randomUUID();

        mockUser = new User();
        mockUser.setId(userId);

        mockDestination = new Destination();
        mockDestination.setId(destId);
        mockDestination.setName("Gunung");
        mockDestination.setLocation("Karo");

        destinationController.authContext = authContext;

        lenient().when(authContext.isAuthenticated()).thenReturn(true);
        lenient().when(authContext.getAuthUser()).thenReturn(mockUser);
    }

    // ========================
    // LIST
    // ========================

    @Test
    @DisplayName("LIST - Auth OK, data ditampilkan")
    void testListAuthenticated() {
        Model model = new ConcurrentModel();
        List<Destination> list = List.of(mockDestination);

        when(destinationService.getAllDestinations(eq(userId), anyString()))
                .thenReturn(list);

        String view = destinationController.list(null, model);

        assertEquals(DestinationView.LIST, view);
        assertTrue(model.containsAttribute("destinations"));
        assertEquals(list, model.getAttribute("destinations"));
    }

    @Test
    @DisplayName("LIST - Dengan search keyword")
    void testListWithSearchKeyword() {
        Model model = new ConcurrentModel();
        List<Destination> list = List.of(mockDestination);

        when(destinationService.getAllDestinations(eq(userId), eq("gunung")))
                .thenReturn(list);

        String view = destinationController.list("gunung", model);

        assertEquals(DestinationView.LIST, view);
        assertTrue(model.containsAttribute("destinations"));
        assertEquals(list, model.getAttribute("destinations"));
        verify(destinationService).getAllDestinations(userId, "gunung");
    }

    @Test
    @DisplayName("LIST - Auth gagal, redirect ke login")
    void testListNotAuthenticated() {
        when(authContext.isAuthenticated()).thenReturn(false);
        Model model = new ConcurrentModel();

        String view = destinationController.list(null, model);

        assertEquals("redirect:/auth/login", view);
        verifyNoInteractions(destinationService);
    }

    // ========================
    // ADD FORM
    // ========================

    @Test
    @DisplayName("ADD FORM - Auth OK, kembalikan view form")
    void testAddFormAuthenticated() {
        Model model = new ConcurrentModel();

        String view = destinationController.addForm(model);

        assertEquals(DestinationView.FORM, view);
        assertTrue(model.containsAttribute("form"));
        assertTrue(model.getAttribute("form") instanceof DestinationForm);
    }

    @Test
    @DisplayName("ADD FORM - Auth gagal, redirect ke login")
    void testAddFormNotAuthenticated() {
        when(authContext.isAuthenticated()).thenReturn(false);
        Model model = new ConcurrentModel();

        String view = destinationController.addForm(model);

        assertEquals("redirect:/auth/login", view);
        verifyNoInteractions(destinationService);
    }

    // ========================
    // ADD SUBMIT
    // ========================

    @Test
    @DisplayName("ADD SUBMIT - Sukses simpan dan redirect list")
    void testAddSubmitSuccess() throws Exception {
        DestinationForm form = new DestinationForm();
        form.setName("Gunung");
        form.setLocation("Karo");

        when(bindingResult.hasErrors()).thenReturn(false);

        String view = destinationController.addSubmit(form, bindingResult, new ConcurrentModel());

        verify(destinationService).addDestination(mockUser, form);
        assertEquals("redirect:/destinations", view);
    }

    @Test
    @DisplayName("ADD SUBMIT - User belum login")
    void testAddSubmitNotAuthenticated() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(false);

        DestinationForm form = new DestinationForm();
        String view = destinationController.addSubmit(form, bindingResult, new ConcurrentModel());

        assertEquals("redirect:/auth/login", view);
        verifyNoInteractions(destinationService);
    }

    @Test
    @DisplayName("ADD SUBMIT - Binding error, kembali ke form")
    void testAddSubmitBindingErrors() throws Exception {
        when(bindingResult.hasErrors()).thenReturn(true);

        DestinationForm form = new DestinationForm();
        form.setName("Gunung");

        String view = destinationController.addSubmit(form, bindingResult, new ConcurrentModel());

        assertEquals(DestinationView.FORM, view);
        verifyNoInteractions(destinationService);
    }

    @Test
    @DisplayName("ADD SUBMIT - Nama kosong, redirect dengan error query")
    void testAddSubmitNameEmpty() throws Exception {
        when(bindingResult.hasErrors()).thenReturn(false);

        DestinationForm form = new DestinationForm();
        form.setName("");

        String view = destinationController.addSubmit(form, bindingResult, new ConcurrentModel());

        assertEquals("redirect:/destinations/add?error=NamaWajibDiisi", view);
        verifyNoInteractions(destinationService);
    }

    @Test
    @DisplayName("ADD SUBMIT - Nama null, redirect dengan error query")
    void testAddSubmitNameNull() throws Exception {
        when(bindingResult.hasErrors()).thenReturn(false);

        DestinationForm form = new DestinationForm();
        form.setName(null);

        String view = destinationController.addSubmit(form, bindingResult, new ConcurrentModel());

        assertEquals("redirect:/destinations/add?error=NamaWajibDiisi", view);
        verifyNoInteractions(destinationService);
    }

    @Test
    @DisplayName("ADD SUBMIT - Gagal upload gambar (IOException)")
    void testAddSubmitIOException() throws Exception {
        DestinationForm form = new DestinationForm();
        form.setName("Gunung");
        form.setLocation("Karo");

        when(bindingResult.hasErrors()).thenReturn(false);
        doThrow(new IOException("upload error"))
                .when(destinationService).addDestination(eq(mockUser), any(DestinationForm.class));

        String view = destinationController.addSubmit(form, bindingResult, new ConcurrentModel());

        assertEquals("redirect:/destinations/add?error=GagalUploadGambar", view);
    }

    @Test
    @DisplayName("ADD SUBMIT - Error lain di service (Exception umum)")
    void testAddSubmitOtherException() throws Exception {
        DestinationForm form = new DestinationForm();
        form.setName("Gunung");
        form.setLocation("Karo");

        when(bindingResult.hasErrors()).thenReturn(false);
        doThrow(new RuntimeException("DB error"))
                .when(destinationService).addDestination(eq(mockUser), any(DestinationForm.class));

        String view = destinationController.addSubmit(form, bindingResult, new ConcurrentModel());

        assertEquals("redirect:/destinations/add?error=ErrorServer", view);
    }

    @Test
    @DisplayName("ADD SUBMIT - Sukses dengan image terisi")
    void testAddSubmitSuccessWithImage() throws Exception {
        DestinationForm form = new DestinationForm();
        form.setName("Gunung");
        form.setLocation("Karo");

        MultipartFile image = mock(MultipartFile.class);
        form.setImage(image);

        when(bindingResult.hasErrors()).thenReturn(false);

        String view = destinationController.addSubmit(form, bindingResult, new ConcurrentModel());

        verify(destinationService).addDestination(mockUser, form);
        assertEquals("redirect:/destinations", view);
    }

    // ========================
    // DETAIL
    // ========================

    @Test
    @DisplayName("DETAIL - Data ada")
    void testDetailFound() {
        when(destinationService.getDestination(userId, destId)).thenReturn(mockDestination);
        Model model = new ConcurrentModel();

        String view = destinationController.detail(destId, model);

        assertEquals(DestinationView.DETAIL, view);
        assertEquals(mockDestination, model.getAttribute("destination"));
    }

    @Test
    @DisplayName("DETAIL - Data tidak ada, redirect list")
    void testDetailNotFound() {
        when(destinationService.getDestination(userId, destId)).thenReturn(null);
        Model model = new ConcurrentModel();

        String view = destinationController.detail(destId, model);

        assertEquals("redirect:/destinations", view);
    }

    @Test
    @DisplayName("DETAIL - Auth gagal")
    void testDetailNotAuthenticated() {
        when(authContext.isAuthenticated()).thenReturn(false);
        Model model = new ConcurrentModel();

        String view = destinationController.detail(destId, model);

        assertEquals("redirect:/auth/login", view);
        verifyNoInteractions(destinationService);
    }

    // ========================
    // EDIT FORM
    // ========================

    @Test
    @DisplayName("EDIT FORM - Data ada, isi form dan kembalikan view form")
    void testEditFormFound() {
        when(destinationService.getDestination(userId, destId)).thenReturn(mockDestination);
        Model model = new ConcurrentModel();

        String view = destinationController.editForm(destId, model);

        assertEquals(DestinationView.FORM, view);
        assertTrue(model.containsAttribute("form"));
        DestinationForm form = (DestinationForm) model.getAttribute("form");
        assertEquals(mockDestination.getName(), form.getName());
        assertEquals(mockDestination.getDescription(), form.getDescription());
        assertEquals(mockDestination.getLocation(), form.getLocation());
        assertEquals(mockDestination.getCategory(), form.getCategory());
        assertEquals(mockDestination.getRating(), form.getRating());
        assertEquals(destId, model.getAttribute("id"));
    }

    @Test
    @DisplayName("EDIT FORM - Data tidak ada, redirect list")
    void testEditFormNotFound() {
        when(destinationService.getDestination(userId, destId)).thenReturn(null);
        Model model = new ConcurrentModel();

        String view = destinationController.editForm(destId, model);

        assertEquals("redirect:/destinations", view);
    }

    @Test
    @DisplayName("EDIT FORM - Auth gagal")
    void testEditFormNotAuthenticated() {
        when(authContext.isAuthenticated()).thenReturn(false);
        Model model = new ConcurrentModel();

        String view = destinationController.editForm(destId, model);

        assertEquals("redirect:/auth/login", view);
        verifyNoInteractions(destinationService);
    }

    // ========================
    // EDIT SUBMIT
    // ========================

    @Test
    @DisplayName("EDIT SUBMIT - Sukses update")
    void testEditSubmitSuccess() throws IOException {
        DestinationForm form = new DestinationForm();
        form.setName("Baru");

        String view = destinationController.editSubmit(destId, form);

        verify(destinationService).updateDestination(destId, form);
        assertEquals("redirect:/destinations", view);
    }

    @Test
    @DisplayName("EDIT SUBMIT - Auth gagal")
    void testEditSubmitNotAuthenticated() throws IOException {
        when(authContext.isAuthenticated()).thenReturn(false);
        DestinationForm form = new DestinationForm();

        String view = destinationController.editSubmit(destId, form);

        assertEquals("redirect:/auth/login", view);
        verifyNoInteractions(destinationService);
    }

    // ========================
    // DELETE
    // ========================

    @Test
    @DisplayName("DELETE - Sukses")
    void testDeleteSuccess() {
        String view = destinationController.delete(destId);

        verify(destinationService).deleteDestination(destId);
        assertEquals("redirect:/destinations", view);
    }

    @Test
    @DisplayName("DELETE - Auth gagal")
    void testDeleteNotAuthenticated() {
        when(authContext.isAuthenticated()).thenReturn(false);

        String view = destinationController.delete(destId);

        assertEquals("redirect:/auth/login", view);
        verifyNoInteractions(destinationService);
    }

    // ========================
    // CHART
    // ========================

    @Test
    @DisplayName("CHART - Auth OK, isi labels & data")
    void testChart() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("Gunung", 2L);
        stats.put("Pantai", 3L);

        when(destinationService.getCategoryStats(userId)).thenReturn(stats);

        Model model = new ConcurrentModel();
        String view = destinationController.chart(model);

        assertEquals(DestinationView.CHART, view);
        assertEquals(stats.keySet(), model.getAttribute("labels"));
        assertEquals(stats.values(), model.getAttribute("data"));
    }

    @Test
    @DisplayName("CHART - Auth gagal")
    void testChartNotAuthenticated() {
        when(authContext.isAuthenticated()).thenReturn(false);
        Model model = new ConcurrentModel();

        String view = destinationController.chart(model);

        assertEquals("redirect:/auth/login", view);
        verifyNoInteractions(destinationService);
    }
}
