package it.univaq.agile.biblionet;

import java.time.LocalDate;

// Un prestito collega una persona a un libro, con la data del prestito e la scadenza
public class Prestito {

	private final Persona persona;
	private final Libro libro;
	private final LocalDate dataPrestito;
	// La scadenza non è final: può essere spostata con il rinnovo
	private LocalDate dataScadenza;
	// Un prestito si può rinnovare una sola volta
	private boolean rinnovato = false;

	public Prestito(Persona persona, Libro libro, LocalDate dataPrestito, LocalDate dataScadenza) {
		this.persona = persona;
		this.libro = libro;
		this.dataPrestito = dataPrestito;
		this.dataScadenza = dataScadenza;
	}

	public Persona getPersona() {
		return persona;
	}

	public Libro getLibro() {
		return libro;
	}

	public LocalDate getDataPrestito() {
		return dataPrestito;
	}

	public LocalDate getDataScadenza() {
		return dataScadenza;
	}

	public boolean isRinnovato() {
		return rinnovato;
	}

	// Rinnovo: la scadenza viene spostata alla nuova data e il prestito risulta rinnovato
	public void rinnova(LocalDate nuovaScadenza) {
		this.dataScadenza = nuovaScadenza;
		this.rinnovato = true;
	}
}
