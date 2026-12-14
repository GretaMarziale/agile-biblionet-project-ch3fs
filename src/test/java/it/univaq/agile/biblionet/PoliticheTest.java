package it.univaq.agile.biblionet;

import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class PoliticheTest {
	private SistemaBiblioteca biblioteca;
	private Persona utente1;
	private Persona utente2;
	private Persona bibliotecario;
	private Persona responsabile;

	// Prima di ogni test: due libri (Harry Potter è una novità, Il Signore degli Anelli no)
	// e quattro persone registrate: due utenti, un bibliotecario e un responsabile
	@BeforeEach
	void preparaBiblioteca() {
		List<String> autoriHarryPotter = new ArrayList<>();
		autoriHarryPotter.add("J.K. Rowling");
		List<String> autoriSignore = new ArrayList<>();
		autoriSignore.add("J.R.R. Tolkien");

		Libro harryPotter = new Libro("Harry Potter", autoriHarryPotter, "Salani", 2000,
				"978-88-04-6", "Fantasy", "Italiano", "10-12", true, true);
		Libro signore = new Libro("Il Signore degli Anelli", autoriSignore, "Bompiani", 1954,
				"978-88-04-8", "Fantasy", "Italiano", "14+", false, true);

		List<Libro> libri = new ArrayList<>();
		libri.add(harryPotter);
		libri.add(signore);
		biblioteca = new SistemaBiblioteca(new Catalogo(libri));

		utente1 = biblioteca.registra("Aurora", "Braconi", Ruolo.UTENTE);
		utente2 = biblioteca.registra("Greta", "Rossi", Ruolo.UTENTE);
		bibliotecario = biblioteca.registra("Anna", "Verdi", Ruolo.BIBLIOTECARIO);
		responsabile = biblioteca.registra("Anna Lou", "Neri", Ruolo.RESPONSABILE);
	}

	@Test
	@DisplayName("Le durate di partenza sono 30 giorni (libri standard) e 14 (novità)")
	void testDurateDiPartenza() {
		assertEquals(30, biblioteca.getPolitiche().getDurataStandard());
		assertEquals(14, biblioteca.getPolitiche().getDurataNovita());
	}

	@Test
	@DisplayName("UE-02A: Dato che il responsabile si trova nella configurazione delle politiche di prestito, quando imposta la durata dei prestiti (e quindi anche dei rinnovi) per libri standard e per le novità, allora il sistema salva le durate...")
	void testResponsabileImpostaLeDurate() {
		// Il responsabile imposta 20 giorni (standard) e 7 giorni (novità)
		assertTrue(biblioteca.impostaDurataPrestiti(responsabile.getCodiceTessera(), 20, 7));
		// Le durate sono state salvate
		assertEquals(20, biblioteca.getPolitiche().getDurataStandard());
		assertEquals(7, biblioteca.getPolitiche().getDurataNovita());
	}

	@Test
	@DisplayName("UE-02A: ... e, al momento di ogni prestito/rinnovo, calcola in automatico la data di restituzione corretta in base al tipo di libro.")
	void testScadenzaCalcolataSecondoIlTipoDiLibro() {
		// Un libro standard e una novità, con le durate di partenza
		Prestito standard = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		Prestito novita = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente2.getCodiceTessera(), "978-88-04-6");
		// La scadenza è la data del prestito più 30 giorni (standard) o più 14 giorni (novità)
		assertEquals(standard.getDataPrestito().plusDays(30), standard.getDataScadenza());
		assertEquals(novita.getDataPrestito().plusDays(14), novita.getDataScadenza());
	}

	@Test
	@DisplayName("Dopo aver cambiato le durate, i nuovi prestiti usano quelle nuove")
	void testNuoveDurateUsateNeiPrestiti() {
		biblioteca.impostaDurataPrestiti(responsabile.getCodiceTessera(), 20, 7);
		Prestito prestito = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		assertEquals(prestito.getDataPrestito().plusDays(20), prestito.getDataScadenza());
	}

	@Test
	@DisplayName("Solo il responsabile può impostare le durate")
	void testSoloIlResponsabileImpostaLeDurate() {
		// Un utente, un bibliotecario e una tessera inesistente non possono cambiare le durate
		assertFalse(biblioteca.impostaDurataPrestiti(utente1.getCodiceTessera(), 20, 7));
		assertFalse(biblioteca.impostaDurataPrestiti(bibliotecario.getCodiceTessera(), 20, 7));
		assertFalse(biblioteca.impostaDurataPrestiti("R9999", 20, 7));
		// Le durate sono rimaste quelle di partenza
		assertEquals(30, biblioteca.getPolitiche().getDurataStandard());
	}

	@Test
	@DisplayName("Una durata di zero giorni o negativa viene rifiutata")
	void testDurataNonValida() {
		assertFalse(biblioteca.impostaDurataPrestiti(responsabile.getCodiceTessera(), 0, 7));
		assertFalse(biblioteca.impostaDurataPrestiti(responsabile.getCodiceTessera(), 20, -1));
		// Le durate sono rimaste quelle di partenza
		assertEquals(30, biblioteca.getPolitiche().getDurataStandard());
		assertEquals(14, biblioteca.getPolitiche().getDurataNovita());
	}
}

