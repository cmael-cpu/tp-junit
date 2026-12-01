package ticketmachine;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class TicketMachineTest {
	private static final int PRICE = 50; // Une constante

	private TicketMachine machine; // l'objet à tester

	@BeforeEach
	public void setUp() {
		machine = new TicketMachine(PRICE); // On initialise l'objet à tester
	}

	@Test
	// On vérifie que le prix affiché correspond au paramètre passé lors de
	// l'initialisation
	// S1 : le prix affiché correspond à l’initialisation.
	void priceIsCorrectlyInitialized() {
		// Paramètres : valeur attendue, valeur effective, message si erreur
		assertEquals(PRICE, machine.getPrice(), "Initialisation incorrecte du prix");
	}

	@Test
	// S2 : la balance change quand on insère de l’argent
	void insertMoneyChangesBalance() {
		// GIVEN : une machine vierge (initialisée dans @BeforeEach)
		// WHEN On insère de l'argent
		machine.insertMoney(10);
		machine.insertMoney(20);
		// THEN La balance est mise à jour, les montants sont correctement additionnés
		assertEquals(10 + 20, machine.getBalance(), "La balance n'est pas correctement mise à jour");
	}

	@Test
	// S3 : on n'imprime pas le ticket si le montant inséré est insuffisant
	void printTicketFailsIfBalanceIsNotSufficient() {
		assertFalse(machine.printTicket(), "Le ticket ne doit pas être imprimé si le montant est insuffisant");
		machine.insertMoney(PRICE-1);
		assertFalse(machine.printTicket(), "Le ticket ne doit pas être imprimé si le montant est insuffisant");
}

	@Test
	// S4 : on imprime le ticket si le montant inséré est suffisant
	void printTicketIfBalanceIsSufficient() {
		machine.insertMoney(PRICE);
		assertTrue(machine.printTicket(), "Le ticket doit être imprimé si le montant est suffisant");
		machine.insertMoney(200);
		assertTrue(machine.printTicket(), "Le ticket doit être imprimé si le montant est suffisant");
	}
	
	@Test
	// S5 : la balance est décrémentée du prix du ticket quand on imprime un ticket
	void printTicketChangesBalance() {
		machine.insertMoney(PRICE-1);
		machine.printTicket();
		assertEquals(PRICE-1, machine.getBalance(),"La balance ne doit pas être décrémentée du prix du ticket si le montant est insuffisant");
		machine.insertMoney(1);
		machine.printTicket();
		assertEquals(0, machine.getBalance(),"La balance doit être décrémentée du prix du ticket si le montant est suffisant");
		machine.insertMoney(PRICE+1);
		machine.printTicket();
		assertEquals(1, machine.getBalance(),"La balance doit être décrémentée du prix du ticket si le montant est suffisant");
	}

	@Test
	//S6 : le montant collecté est mis à jour quand on imprime un ticket (pas avant)
	void totalIsCorrectlyUpdated() {
		machine.insertMoney(PRICE);
		assertEquals(0, machine.getTotal(), "Le montant collecté doit être mis à jour après l'impression du ticket");
		machine.printTicket();
		assertEquals(PRICE, machine.getTotal(), "Le montant collecté doit être mis à jour quand on imprime un ticket");
		
		machine.insertMoney(PRICE - 1);
		assertEquals(PRICE, machine.getTotal(), "Le montant collecté doit être mis à jour après l'impression du ticket");
		machine.printTicket();
		assertEquals(PRICE, machine.getTotal(), "Le montant collecté ne doit pas être mis à jour quand le ticket n'est pas imprimé");
		
		machine.insertMoney(2);
		assertEquals(PRICE, machine.getTotal(), "Le montant collecté doit être mis à jour après l'impression du ticket");
		machine.printTicket();
		assertEquals(2*PRICE, machine.getTotal(), "Le montant collecté doit être mis à jour quand on imprime un ticket");
	}

	@Test
	//S7 : refund() rend correctement la monnaie
	void refundsCorrectly() {
		machine.insertMoney(PRICE);
		assertEquals(PRICE, machine.refund(), "La machine ne rend pas la bonne somme d'argent");
		machine.insertMoney(PRICE+1);
		assertEquals(PRICE+1, machine.refund(), "La machine ne rend pas la bonne somme d'argent");
		machine.insertMoney(PRICE-1);
		assertEquals(PRICE-1, machine.refund(), "La machine ne rend pas la bonne somme d'argent");
		machine.insertMoney(6);
		assertEquals(6, machine.refund(), "La machine ne rend pas la bonne somme d'argent");
	}

	@Test
	//S8 : refund() remet la balance à zéro
	void refundResetsBalance() {
		machine.insertMoney(PRICE);
		machine.refund();
		assertEquals(0, machine.getBalance(), "La machine ne remet pas la balance à zéro");
		machine.insertMoney(60);
		machine.refund();
		assertEquals(0, machine.getBalance(), "La machine ne remet pas la balance à zéro");
		machine.insertMoney(PRICE-1);
		machine.refund();
		assertEquals(0, machine.getBalance(), "La machine ne remet pas la balance à zéro");
	}

	@Test
	//S9 : on ne peut pas insérer un montant négatif
	void cannotInsertNegativeAmount() {
		assertThrows(IllegalArgumentException.class, () -> machine.insertMoney(-PRICE), "La machine ne devrait pas permettre d'insérer un montant négatif");
		assertThrows(IllegalArgumentException.class, () -> machine.insertMoney(-1), "La machine ne devrait pas permettre d'insérer un montant négatif");
		assertThrows(IllegalArgumentException.class, () -> machine.insertMoney(0), "La machine ne devrait pas permettre d'insérer un montant nul");
		assertDoesNotThrow(() -> machine.insertMoney(1), "La machine doit permettre d'entrer un montant positif");
	}

	@Test
	//S10 : on ne peut pas créer de machine qui délivre des tickets dont le prix est négatif
	void cannotHaveNegativePrice() {
		assertThrows(IllegalArgumentException.class, () -> new TicketMachine(-PRICE));
		assertThrows(IllegalArgumentException.class, () -> new TicketMachine(-1));
		assertThrows(IllegalArgumentException.class, () -> new TicketMachine(0));
		assertDoesNotThrow(() -> new TicketMachine(1));

	}
}
