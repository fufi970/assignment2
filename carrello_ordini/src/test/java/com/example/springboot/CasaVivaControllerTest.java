package com.example.springboot;

import com.example.springboot.cart.*;
import com.example.springboot.order.*;
import com.example.springboot.user.*;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CasaVivaControllerTest {

    private final MockMvc pages = MockMvcBuilders.standaloneSetup(
            new PageController("http://localhost:8081"), new HealthController()).build();

    @Test
    void homeAndIndexAreAvailable() throws Exception {
        pages.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("index"));
        pages.perform(get("/index.html")).andExpect(status().isOk()).andExpect(view().name("index"));
    }

    @Test
    void healthReturns200() throws Exception {
        pages.perform(get("/health")).andExpect(status().isOk()).andExpect(content().string(""));
    }

    @Test
    void protectedPagesRedirectToLoginWhenAnonymous() throws Exception {
        for (String path : List.of("/carrello.html", "/checkout.html", "/ordini.html")) {
            pages.perform(get(path)).andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login.html"));
        }
    }

    @Test
    void registrationDelegatesAndReturnsCreatedData() {
        RegistrazioneService service = mock(RegistrazioneService.class);
        RegistrazioneController controller = new RegistrazioneController(service);
        RegistrazioneRequest request = new RegistrazioneRequest("Mario", "Rossi", "mario@test.it", "password1");
        when(service.registra(request)).thenReturn(new RegistrazioneResponse(1L, 2L, "Mario", "Rossi", "mario@test.it"));

        RegistrazioneResponse response = controller.registra(request);

        assertEquals(1L, response.utenteId());
        assertEquals(2L, response.carrelloId());
        verify(service).registra(request);
    }

    @Test
    void loginCreatesSessionAndLogoutInvalidatesIt() {
        UtenteRepository users = mock(UtenteRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        Utente user = mock(Utente.class);
        when(users.findByEmailIgnoreCase("mario@test.it")).thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(7L);
        when(user.getNome()).thenReturn("Mario");
        when(user.getCognome()).thenReturn("Rossi");
        when(user.getPasswordHash()).thenReturn("hash");
        when(encoder.matches("password1", "hash")).thenReturn(true);
        LoginPageController controller = new LoginPageController(users, encoder);
        MockHttpSession session = new MockHttpSession();

        LoginForm form = new LoginForm();
        form.setEmail("mario@test.it");
        form.setPassword("password1");
        String result = controller.login(form,
                mock(org.springframework.validation.BindingResult.class), session, mock(org.springframework.ui.Model.class));

        assertEquals("redirect:/index.html", result);
        assertEquals(7L, session.getAttribute("utenteId"));
        assertEquals("MR", session.getAttribute("utenteIniziali"));
        controller.logout(session);
        assertTrue(session.isInvalid());
    }

    @Test
    void cartSupportsListAddUpdateAndDeleteForAuthenticatedUser() {
        CarrelloRigaService service = mock(CarrelloRigaService.class);
        CarrelloRigaController controller = new CarrelloRigaController(service);
        MockHttpSession session = authenticatedSession();
        AggiungiCarrelloRigaRequest add = new AggiungiCarrelloRigaRequest("507f1f77bcf86cd799439011");
        AggiungiCarrelloRigaResponse line = new AggiungiCarrelloRigaResponse(1L, 2L, add.prodottoId(), 1);
        when(service.elenco(7L)).thenReturn(List.of(line));
        when(service.aggiungi(7L, add.prodottoId())).thenReturn(line);

        assertEquals(1, controller.elenco(session).size());
        assertEquals(201, controller.aggiungi(add, session).getStatusCode().value());
        controller.aggiornaQuantita(add.prodottoId(), new AggiornaQuantitaCarrelloRigaRequest(3), session);
        controller.elimina(add.prodottoId(), session);
        verify(service).aggiornaQuantita(7L, add.prodottoId(), 3);
        verify(service).elimina(7L, add.prodottoId());
    }

    @Test
    void checkoutRequiresLoginAndDelegatesForAuthenticatedUser() {
        CheckoutService service = mock(CheckoutService.class);
        CheckoutController controller = new CheckoutController(service);
        CheckoutRequest request = new CheckoutRequest("Mario", "Rossi", "Via Roma 1", "Roma", "00100", "CARTA");
        when(service.conferma(7L, request)).thenReturn(new CheckoutResponse(9L, "CV-9", BigDecimal.TEN));

        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> controller.conferma(request, new MockHttpSession()));
        assertEquals("CV-9", controller.conferma(request, authenticatedSession()).numeroOrdine());
        verify(service).conferma(7L, request);
    }

    @Test
    void ordersAndXmlAreRestrictedToAuthenticatedUser() {
        OrdineQueryService query = mock(OrdineQueryService.class);
        OrdineController orders = new OrdineController(query);
        OrdineResponse response = new OrdineResponse(9L, "CV-9", "CONFERMATO", BigDecimal.TEN,
                "Mario", "Rossi", "Via Roma 1", "Roma", "00100", "CARTA", LocalDateTime.now(), List.of());
        when(query.elenco(7L)).thenReturn(List.of(response));
        when(query.dettaglio(7L, 9L)).thenReturn(response);
        MockHttpSession session = authenticatedSession();
        assertEquals(1, orders.elenco(session).size());
        assertEquals(9L, orders.dettaglio(9L, session).id());
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> orders.elenco(new MockHttpSession()));

        OrdineXmlService xml = mock(OrdineXmlService.class);
        when(xml.dettaglio(7L, 9L)).thenReturn("<ordine><id>9</id><elemento/></ordine>");
        OrdineXmlController xmlController = new OrdineXmlController(xml);
        assertTrue(xmlController.dettaglioXml(9L, session).getBody().contains("<ordine>"));
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> xmlController.dettaglioXml(9L, new MockHttpSession()));
    }

    private MockHttpSession authenticatedSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("utenteId", 7L);
        return session;
    }
}
