package it.univaq.agile.biblionet;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.*;

public class AccessoTest {
	private SistemaBiblioteca sistema;
	private Persona utente;
	private Persona bibliotecario;
	private Persona responsabile;

	// Prima di ogni test: un sistema con tre persone registrate, una per ruolo
	@BeforeEach
	void preparaSistema() {
		sistema = new SistemaBiblioteca();
		utente = sistema.registra("Aurora", "Braconi", Ruolo.UTENTE);
		bibliotecario = sistema.registra("Anna", "Verdi", Ruolo.BIBLIOTECARIO);
		responsabile = sistema.registra("Greta", "Rossi", Ruolo.RESPONSABILE);
	}

	@Test
	@DisplayName("UE-16: Dato che una persona registrata si trova nella schermata di accesso, quando inserisce il numero della propria tessera, allora il sistema la riconosce...")
	void testAccessoConTesseraValida() {
		assertSame(utente, sistema.accedi(utente.getCodiceTessera()));
	}

	@Test
	@DisplayName("UE-16: ... e mostra le funzioni del suo ruolo (utente, bibliotecario o responsabile, …)")
	void testFunzioniDiversePerRuolo() {
		// Ogni persona accede con la sua tessera e il sistema le restituisce le funzioni del suo ruolo
		List<String> funzioniUtente = sistema.accedi(utente.getCodiceTessera()).getFunzioni();
		List<String> funzioniBibliotecario = sistema.accedi(bibliotecario.getCodiceTessera()).getFunzioni();
		List<String> funzioniResponsabile = sistema.accedi(responsabile.getCodiceTessera()).getFunzioni();
		// Ogni ruolo ha almeno una funzione da mostrare
		assertFalse(funzioniUtente.isEmpty());
		assertFalse(funzioniBibliotecario.isEmpty());
		assertFalse(funzioniResponsabile.isEmpty());
		// I tre ruoli vedono funzioni diverse tra loro
		assertNotEquals(funzioniUtente, funzioniBibliotecario);
		assertNotEquals(funzioniBibliotecario, funzioniResponsabile);
		assertNotEquals(funzioniUtente, funzioniResponsabile);
	}

	@Test
	@DisplayName("UE-16: ... in base al prefisso della tessera")
	void testAccessoRiconosceIlRuolo() {
		assertEquals(Ruolo.UTENTE, sistema.accedi(utente.getCodiceTessera()).getRuolo());
		assertEquals(Ruolo.BIBLIOTECARIO, sistema.accedi(bibliotecario.getCodiceTessera()).getRuolo());
		assertEquals(Ruolo.RESPONSABILE, sistema.accedi(responsabile.getCodiceTessera()).getRuolo());
	}


	@Test
	@DisplayName("Una tessera inesistente non dà accesso")
	void testAccessoConTesseraInesistente() {
		assertNull(sistema.accedi("U9999"));
	}

	@Test
	@DisplayName("Senza inserire nessuna tessera (null) non si accede")
	void testAccessoSenzaTessera() {
		assertNull(sistema.accedi(null));
	}
}
