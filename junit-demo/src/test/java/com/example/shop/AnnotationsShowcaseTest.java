package com.example.shop;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Order;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DEMONSTREAZA: adnotarile utile din JUnit 5 si ciclul de viata al testelor.
 *
 * Ordinea de executie a lifecycle-ului:
 *   @BeforeAll (o data, static)
 *     -> pentru fiecare test: @BeforeEach -> @Test -> @AfterEach
 *   @AfterAll (o data, static)
 *
 * JUnit creeaza O INSTANTA NOUA a clasei pentru FIECARE test
 * (de aceea @BeforeAll/@AfterAll trebuie sa fie statice) => izolare intre teste.
 */
@DisplayName("Adnotari JUnit 5 - showcase")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AnnotationsShowcaseTest {

    private static int testCounter;
    private BankAccount account;

    // ---------- Lifecycle ----------

    @BeforeAll
    static void initSuite() {
        // Setup SCUMP, partajat: pornire container, conexiune DB de test etc.
        // Ruleaza O SINGURA DATA, inaintea tuturor testelor din clasa.
        testCounter = 0;
        System.out.println(">> @BeforeAll: pregatim resursele suitei");
    }

    @AfterAll
    static void tearDownSuite() {
        System.out.println(">> @AfterAll: eliberam resursele; teste rulate: " + testCounter);
    }

    @BeforeEach
    void initTest() {
        // Ruleaza inaintea FIECARUI test => fiecare test primeste stare proaspata
        account = new BankAccount("RO49TEST", 100.0);
        testCounter++;
    }

    @AfterEach
    void tearDownTest() {
        // Curatenie dupa fiecare test (stergere fisiere temporare, reset mock-uri etc.)
        account = null;
    }

    // ---------- @DisplayName + @Order ----------

    @Test
    @Order(1)
    @DisplayName("✔ Nume prietenos in raport, cu spatii si diacritice")
    void displayName_makesReportsReadable() {
        assertEquals(100.0, account.getBalance());
    }

    // ---------- @Disabled ----------

    @Test
    @Order(2)
    @Disabled("Bug cunoscut: JIRA-1234 - se reactiveaza dupa fix")
    void disabled_skippedWithReason() {
        fail("Nu ruleaza niciodata cat timp e @Disabled");
    }

    // ---------- @Tag ----------

    @Test
    @Order(3)
    @Tag("fast")
    @Tag("smoke")
    void tags_allowSelectiveRuns() {
        // Ruleaza doar testele cu un tag:
        //   mvn test -Dgroups=fast
        // sau exclude-le:
        //   mvn test -DexcludedGroups=slow
        account.deposit(50);
        assertEquals(150.0, account.getBalance());
    }

    // ---------- @Timeout ----------

    @Test
    @Order(4)
    @Timeout(value = 500, unit = TimeUnit.MILLISECONDS)
    void timeout_failsIfTooSlow() throws InterruptedException {
        // Pica automat daca dureaza peste 500ms - util contra buclelor infinite
        Thread.sleep(50);
        assertTrue(true);
    }

    // ---------- @RepeatedTest ----------

    @RepeatedTest(value = 3, name = "{displayName} - rulare {currentRepetition}/{totalRepetitions}")
    @Order(5)
    @DisplayName("Test repetat (util pentru cod nedeterminist)")
    void repeatedTest_runsMultipleTimes(RepetitionInfo info) {
        // Fiecare repetitie primeste @BeforeEach propriu => stare proaspata
        assertEquals(100.0, account.getBalance(),
            "Repetitia " + info.getCurrentRepetition() + " a primit un cont nou");
    }

    // ---------- @Nested ----------

    @Nested
    @DisplayName("Dupa un depozit de 50 lei")
    class AfterDeposit {

        @BeforeEach
        void deposit() {
            account.deposit(50);
        }

        @Test
        @DisplayName("soldul devine 150")
        void balanceIsUpdated() {
            assertEquals(150.0, account.getBalance());
        }

        @Test
        @DisplayName("se poate retrage tot soldul nou")
        void canWithdrawEverything() {
            assertDoesNotThrow(() -> account.withdraw(150));
            assertEquals(0.0, account.getBalance());
        }
    }
}
