package com.example.shop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DEMONSTREAZA: testarea exceptiilor cu JUnit 5.
 *  - assertThrows: verifica TIPUL exceptiei si iti da instanta pentru verificari extra
 *  - assertThrowsExactly: nu accepta subclase
 *  - assertDoesNotThrow: documenteaza explicit ca un apel valid NU arunca
 */
@DisplayName("BankAccount - testarea exceptiilor")
class BankAccountExceptionTest {

    private BankAccount account;

    @BeforeEach
    void setUp() {
        account = new BankAccount("RO49AAAA1B31007593840000", 100.0);
    }

    @Test
    @DisplayName("withdraw() peste sold arunca InsufficientFundsException")
    void withdraw_moreThanBalance_throwsInsufficientFunds() {
        // Act + Assert: assertThrows primeste tipul asteptat si un lambda cu actiunea
        BankAccount.InsufficientFundsException ex = assertThrows(
            BankAccount.InsufficientFundsException.class,
            () -> account.withdraw(500.0)
        );

        // Bonus: putem verifica si mesajul / starea exceptiei
        assertTrue(ex.getMessage().contains("Fonduri insuficiente"));
        assertTrue(ex.getMessage().contains("sold=100.0"));

        // Important: dupa esec, starea NU trebuie sa se fi schimbat
        assertEquals(100.0, account.getBalance());
    }

    @Test
    @DisplayName("deposit() cu suma negativa arunca IllegalArgumentException")
    void deposit_negativeAmount_throwsIllegalArgument() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> account.deposit(-50.0)
        );
        assertEquals("Suma depusa trebuie sa fie pozitiva", ex.getMessage());
    }

    @Test
    @DisplayName("assertThrowsExactly nu accepta subclase ale exceptiei")
    void withdraw_zeroAmount_throwsExactlyIllegalArgument() {
        // Daca aici s-ar arunca o SUBCLASA de IllegalArgumentException, testul ar pica.
        // Cu assertThrows obisnuit, subclasa ar fi acceptata.
        assertThrowsExactly(
            IllegalArgumentException.class,
            () -> account.withdraw(0)
        );
    }

    @Test
    @DisplayName("assertDoesNotThrow documenteaza un apel valid")
    void withdraw_validAmount_doesNotThrow() {
        assertDoesNotThrow(() -> account.withdraw(30.0));
        assertEquals(70.0, account.getBalance());
    }

    @Nested
    @DisplayName("Cand contul este blocat")
    class WhenAccountIsFrozen {

        @BeforeEach
        void freezeAccount() {
            // Ruleaza DUPA setUp() din clasa exterioara
            account.freeze();
        }

        @Test
        @DisplayName("orice operatie arunca IllegalStateException")
        void anyOperation_throwsIllegalState() {
            assertAll(
                () -> assertThrows(IllegalStateException.class, () -> account.deposit(10)),
                () -> assertThrows(IllegalStateException.class, () -> account.withdraw(10))
            );
        }
    }

    @Test
    @DisplayName("Constructorul valideaza argumentele")
    void constructor_invalidArguments_throw() {
        assertAll(
            () -> assertThrows(IllegalArgumentException.class,
                    () -> new BankAccount(null, 100)),
            () -> assertThrows(IllegalArgumentException.class,
                    () -> new BankAccount("  ", 100)),
            () -> assertThrows(IllegalArgumentException.class,
                    () -> new BankAccount("RO49AAAA", -1))
        );
    }
}
