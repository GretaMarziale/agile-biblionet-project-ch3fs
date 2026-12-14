package it.univaq.agile.biblionet;

import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class CodaTest {
	private SistemaBiblioteca biblioteca;
	private Persona utente1;
	private Persona utente2;
	private Persona bibliotecario;
	private Libro harryPotter;

	// Prima di ogni test: una biblioteca con Harry Potter (disponibile) e due utenti registrati
	@BeforeEach
	void preparaBiblioteca() {
		List<String> autori = new ArrayList<>();
		autori.add("J.K. Rowling");
		harryPotter = new Libro("Harry Potter", autori, "Salani", 2000,
				"978-88-04-6", "Fantasy", "Italiano", "10-12", true, true);
		List<Libro> libri = new ArrayList<>();
		libri.add(harryPotter);
		biblioteca = new SistemaBiblioteca(new Catalogo(libri));

		utente1 = biblioteca.registra("Aurora", "Braconi", Ruolo.UTENTE);
		utente2 = biblioteca.registra("Greta", "Rossi", Ruolo.UTENTE);
		bibliotecario = biblioteca.registra("Anna", "Verdi", Ruolo.BIBLIOTECARIO);

	}

	@Test
	@DisplayName("UE-17: Dato che un libro è 'riservato' o 'disponibile', quando un utente lo prenota, allora il sistema lo inserisce nella coda d'attesa di quel libro...")
	void testPrenotazioneDiLibroInPrestitoMetteInCoda() {
		// Il primo utente prende in prestito Harry Potter: ora è occupato
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
		// Il secondo utente lo prenota e va in coda
		assertTrue(biblioteca.prenota(utente2.getCodiceTessera(), "978-88-04-6"));
		assertEquals(1, harryPotter.posizioneInCoda(utente2));
	}

	@Test
	@DisplayName("UE-17: ... e, alla restituzione della copia, la riserva al primo utente della coda invece di renderla disponibile...")
	void testRestituzioneRiservaLaCopiaAlPrimo() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
		biblioteca.prenota(utente2.getCodiceTessera(), "978-88-04-6");
		// Il primo utente restituisce il libro
		biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-6");
		// La copia non è disponibile per tutti: è riservata al secondo utente, che è primo in coda
		assertFalse(harryPotter.isDisponibile());
		assertEquals(utente2, harryPotter.primoInCoda());
	}

	@Test
	@DisplayName("UE-17: ... (se la coda non è vuota).")
	void testRestituzioneSenzaCodaRendeDisponibile() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
		biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-6");
		// se la coda è vuota la copia restituita torna disponibile
		assertTrue(harryPotter.isDisponibile());
	}

	@Test
	@DisplayName("La coda rispetta l'ordine di arrivo")
	void testOrdineDellaCoda() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
		Persona terzo = biblioteca.registra("Luca", "Bianchi", Ruolo.UTENTE);
		biblioteca.prenota(utente2.getCodiceTessera(), "978-88-04-6");
		biblioteca.prenota(terzo.getCodiceTessera(), "978-88-04-6");
		assertEquals(1, harryPotter.posizioneInCoda(utente2));
		assertEquals(2, harryPotter.posizioneInCoda(terzo));
	}

	@Test
	@DisplayName("Con una tessera o un ISBN inesistenti non si può prenotare")
	void testPrenotazioneConDatiInesistenti() {
		assertFalse(biblioteca.prenota("U9999", "978-88-04-6"));
		assertFalse(biblioteca.prenota(utente1.getCodiceTessera(), "000-00-00-0"));
	}
	
	@Test
	@DisplayName("UE-06: Dato che un utente è in coda d'attesa per un libro, quando visualizza la coda, allora il sistema gli mostra la sua posizione...")
	void testUtenteVedeLaSuaPosizione() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
		Persona terzo = biblioteca.registra("Luca", "Bianchi", Ruolo.UTENTE);
		biblioteca.prenota(utente2.getCodiceTessera(), "978-88-04-6");
		biblioteca.prenota(terzo.getCodiceTessera(), "978-88-04-6");
		// Ognuno vede la propria posizione (utente1 ha preso in prestito, quindi non è più in coda)
		assertEquals(1, biblioteca.posizioneInCoda(utente2.getCodiceTessera(), "978-88-04-6"));
		assertEquals(2, biblioteca.posizioneInCoda(terzo.getCodiceTessera(), "978-88-04-6"));
	}

	@Test
	@DisplayName("UE-06: ... così da sapere quando sarà il suo turno.")
	void testLaPosizioneAvanza() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
		Persona terzo = biblioteca.registra("Luca", "Bianchi", Ruolo.UTENTE);
		biblioteca.prenota(utente2.getCodiceTessera(), "978-88-04-6");
		biblioteca.prenota(terzo.getCodiceTessera(), "978-88-04-6");
		// Il primo restituisce, il secondo in coda ritira: il terzo avanza al primo posto (la posizione avanza quando chi precede ritira il libro)
		biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-6");
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente2.getCodiceTessera(), "978-88-04-6");
		assertEquals(1, biblioteca.posizioneInCoda(terzo.getCodiceTessera(), "978-88-04-6"));
	}

	@Test
	@DisplayName("Chi non è in coda, o usa una tessera o un ISBN inesistenti, non ha nessuna posizione (0)")
	void testPosizioneZeroSeNonInCoda() {
		assertEquals(0, biblioteca.posizioneInCoda(utente1.getCodiceTessera(), "978-88-04-6"));
		assertEquals(0, biblioteca.posizioneInCoda("U9999", "978-88-04-6"));
		assertEquals(0, biblioteca.posizioneInCoda(utente1.getCodiceTessera(), "000-00-00-0"));
	}

}