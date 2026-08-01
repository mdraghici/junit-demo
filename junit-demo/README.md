# JUnit 5 Demo — Unit Testing în Java

Proiect didactic care demonstrează, pe un mini-domeniu de e-commerce (comenzi, plăți, cont bancar), toate conceptele de bază ale unit testing-ului cu **JUnit 5** și **Mockito**.

## Rulare

```bash
mvn test                        # toate testele
mvn test -Dtest=PriceCalculatorTest   # o singură clasă
mvn test -Dgroups=fast          # doar testele cu @Tag("fast")
```

Cerințe: JDK 21+, Maven 3.8+.

## Harta conceptelor → fișiere

| Concept | Fișier de test |
|---|---|
| AAA (Arrange-Act-Assert) + Given-When-Then | `PriceCalculatorTest` |
| Asserts simple (`assertEquals`, `assertTrue`, `assertAll`, delta pe double) | `PriceCalculatorTest` |
| Testarea excepțiilor (`assertThrows`, `assertThrowsExactly`, `assertDoesNotThrow`) | `BankAccountExceptionTest` |
| Parametrized testing (`@ValueSource`, `@CsvSource`, `@CsvFileSource`, `@MethodSource`, `@EnumSource`) | `ParameterizedTestsDemo` (+ `resources/vat-cases.csv`) |
| Adnotări utile (`@BeforeAll/Each`, `@AfterAll/Each`, `@DisplayName`, `@Nested`, `@Disabled`, `@Tag`, `@Timeout`, `@RepeatedTest`, `@Order`) | `AnnotationsShowcaseTest` |
| Test doubles scrise de mână: dummy, stub, fake, spy | `TestDoublesHandwrittenTest` + pachetul `doubles/` |
| Mocks & stubs cu Mockito (`@Mock`, `when/thenReturn`, `thenThrow`, `verify`, `never`, `ArgumentCaptor`, `verifyNoInteractions`) | `OrderServiceIsolatedTest` |
| **Isolated** vs **Social** unit testing | `OrderServiceIsolatedTest` vs `OrderServiceSocialTest` |

## Codul de producție (`src/main/java`)

- `PriceCalculator` — logică pură, fără dependințe (ținta ideală pentru teste simple și parametrizate)
- `BankAccount` — clasă cu stare și reguli care aruncă excepții (inclusiv una custom)
- `Order`, `OrderRepository`, `PaymentGateway`, `EmailNotifier` — modelul și porturile
- `DiscountPolicy` — colaborator real cu logică pură
- `InMemoryOrderRepository` — implementare in-memory; în teste joacă rol de **fake**
- `OrderService` — SUT-ul principal: orchestrează discount → plată → persistență → email

## Cele două noțiuni-cheie de reținut

### Taxonomia test doubles (Meszaros)

- **Dummy** — doar umple un parametru, nu e folosit
- **Stub** — răspunsuri pre-configurate; alimentează SUT-ul cu date
- **Fake** — implementare reală dar simplificată (repo in-memory)
- **Spy** — înregistrează apelurile pentru inspecție ulterioară
- **Mock** — obiect pe care îi *verifici* interacțiunile (`verify(...)`)

Stub/fake → verificare de **stare**. Mock/spy → verificare de **comportament**.

### Isolated (solitary) vs Social (sociable)

- **Isolated** (`OrderServiceIsolatedTest`): *toți* colaboratorii sunt mock-uiți. Eșecul e localizat precis în SUT, testele sunt ultra-rapide, dar sunt cuplate la implementare (refactorizarea interacțiunilor le sparge). Școala „mockist" / londoneză.
- **Social** (`OrderServiceSocialTest`): colaboratorii reali sunt păstrați (DiscountPolicy real, repo in-memory real); se înlocuiește doar granița externă (gateway-ul de plată). Testele verifică integrarea reală și rezistă la refactorizare, dar un eșec poate proveni din orice colaborator. Școala „clasică" / Detroit.

Aceleași scenarii sunt scrise în ambele stiluri — comparați-le una lângă alta.
