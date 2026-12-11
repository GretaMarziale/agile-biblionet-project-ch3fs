package it.univaq.agile.biblionet;

import java.time.LocalDate;

// Le politiche di prestito decise dal responsabile (UE-02A).
// Una sola durata per tipo di libro: vale sia per il prestito sia per il rinnovo (UE-13),
// perché il rinnovo proroga la scadenza "della stessa durata" del prestito.
public class Politiche {

	// Durate di partenza, prese dalle regole del dominio: 30 giorni per i libri standard, 14 per le novità
	private int durataStandard = 30;
	private int durataNovita = 14;

	public int getDurataStandard() {
		return durataStandard;
	}

	public int getDurataNovita() {
		return durataNovita;
	}

	// Salva le nuove durate. Una durata di zero giorni o negativa non ha senso: in quel caso non cambia nulla
	public boolean impostaDurate(int durataStandard, int durataNovita) {
		if (durataStandard <= 0 || durataNovita <= 0) return false;
		this.durataStandard = durataStandard;
		this.durataNovita = durataNovita;
		return true;
	}

	// La durata che spetta a un libro in base al suo tipo (novità o standard)
	public int getDurata(Libro libro) {
		if (libro.isNovita()) return durataNovita;
		return durataStandard;
	}

	// Calcola la data di restituzione partendo da una data:
	// - per un prestito si parte dal giorno del prestito
	// - per un rinnovo si parte dalla scadenza attuale
	public LocalDate calcolaScadenza(Libro libro, LocalDate dataDiPartenza) {
		return dataDiPartenza.plusDays(getDurata(libro));
	}
}
