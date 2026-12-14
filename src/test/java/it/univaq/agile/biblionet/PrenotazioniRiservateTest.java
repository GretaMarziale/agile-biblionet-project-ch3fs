package it.univaq.agile.biblionet;

import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class PrenotazioniRiservateTest {
    private SistemaBiblioteca biblioteca;
    private Persona utente1;
    private Persona utente2;
    private Persona bibliotecario;
    private Libro harryPotter;

    // Prima di ogni test: Harry Potter disponibile e due utenti registrati.
    @BeforeEach
    void preparaBiblioteca() {
        List<String> autori = new ArrayList<>();
        autori.add("J.K. Rowling");

        harryPotter = new Libro(
            "Harry Potter", autori, "Salani", 2000, "978-88-04-6",
            "Fantasy", "Italiano", "10-12", true, true
        );

        List<Libro> libri = new ArrayList<>();
        libri.add(harryPotter);

        biblioteca = new SistemaBiblioteca(new Catalogo(libri));
        utente1 = biblioteca.registra("Aurora", "Braconi", Ruolo.UTENTE);
        utente2 = biblioteca.registra("Greta", "Rossi", Ruolo.UTENTE);
        bibliotecario = biblioteca.registra("Anna", "Verdi", Ruolo.BIBLIOTECARIO);
    }

    @Test
    @DisplayName("Dato che una copia è riservata a un utente, quando il bibliotecario registra il prestito a quell'utente, allora il prestito viene registrato")
    void testPrestitoAlPrimoInCoda() {
        biblioteca.prenota(utente1.getCodiceTessera(), "978-88-04-6");
        Prestito prestito = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
        assertNotNull(prestito);
        // Dopo il ritiro, l'utente esce dalla coda.
        assertEquals(0, harryPotter.posizioneInCoda(utente1));
    }

    @Test
    @DisplayName("Dato che una copia è riservata a un utente, quando il prestito è chiesto per un altro utente, allora viene rifiutato")
    void testPrestitoAdAltroUtenteRifiutato() {
        biblioteca.prenota(utente1.getCodiceTessera(), "978-88-04-6");
        assertNull(biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente2.getCodiceTessera(), "978-88-04-6"));
        // La copia resta riservata al primo utente in coda.
        assertEquals(utente1, harryPotter.primoInCoda());
    }

    @Test
    @DisplayName("Dopo il ritiro del primo, il secondo in coda diventa il primo")
    void testDopoRitiroIlSecondoDiventaPrimo() {
        biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
        biblioteca.prenota(utente2.getCodiceTessera(), "978-88-04-6");
        biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-6");
        assertNotNull(biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente2.getCodiceTessera(), "978-88-04-6"));
        assertNull(harryPotter.primoInCoda());
    }

    @Test
    @DisplayName("UE-05: Dato che il bibliotecario si trova nella schermata delle prenotazioni, quando le visualizza, allora il sistema mostra le copie in stato 'riservato'...")
    void testElencoCopieRiservate() {
        biblioteca.prenota(utente1.getCodiceTessera(), "978-88-04-6");
        List<Libro> riservate = biblioteca.getCopieRiservate(bibliotecario.getCodiceTessera());
        // Harry Potter è l'unico libro del catalogo ed è riservato.
        assertEquals(1, riservate.size());
        assertSame(harryPotter, riservate.get(0));
    }

    @Test
    @DisplayName("UE-05: ... insieme ai dati dell'utente destinatario, così da consegnare la copia alla persona corretta")
    void testCopiaRiservataMostraIlDestinatario() {
        biblioteca.prenota(utente1.getCodiceTessera(), "978-88-04-6");
        // Il secondo utente si accoda; il destinatario resta il primo.
        biblioteca.prenota(utente2.getCodiceTessera(), "978-88-04-6");
        Persona destinatario = biblioteca.getCopieRiservate(bibliotecario.getCodiceTessera()).get(0).primoInCoda();
        assertEquals("Aurora", destinatario.getNome());
        assertEquals("Braconi", destinatario.getCognome());
        assertEquals(utente1.getCodiceTessera(), destinatario.getCodiceTessera());
    }

    @Test
    @DisplayName("Una copia disponibile o in prestito (senza coda) non è riservata")
    void testCopiaDisponibileOInPrestitoNonRiservata() {
        assertTrue(biblioteca.getCopieRiservate(bibliotecario.getCodiceTessera()).isEmpty());
        biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
        assertTrue(biblioteca.getCopieRiservate(bibliotecario.getCodiceTessera()).isEmpty());
    }

    @Test
    @DisplayName("Dopo la restituzione di un libro con coda, la copia risulta riservata")
    void testCopiaRiservataDopoRestituzione() {
        biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
        biblioteca.prenota(utente2.getCodiceTessera(), "978-88-04-6");
        // Finché è in prestito, la copia non compare tra quelle da consegnare.
        assertTrue(biblioteca.getCopieRiservate(bibliotecario.getCodiceTessera()).isEmpty());
        biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-6");
        // Dopo il rientro, il libro compare tra le copie riservate.
        List<Libro> riservate = biblioteca.getCopieRiservate(bibliotecario.getCodiceTessera());
        assertEquals(1, riservate.size());
        assertSame(harryPotter, riservate.get(0));
    }
    
    @Test
    @DisplayName("Solo il bibliotecario può vedere le copie riservate")
    void testSoloIlBibliotecarioVedeLeCopieRiservate() {
        biblioteca.prenota(utente1.getCodiceTessera(), "978-88-04-6");
        // Un utente e una tessera inesistente non vedono nulla (null = rifiutato).
        assertNull(biblioteca.getCopieRiservate(utente1.getCodiceTessera()));
        assertNull(biblioteca.getCopieRiservate("X9999"));
    }

}
