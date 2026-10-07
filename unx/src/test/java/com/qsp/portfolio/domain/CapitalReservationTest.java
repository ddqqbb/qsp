package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CapitalReservationTest {
    private static final UUID PORTFOLIO = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID RESERVATION = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID INTENT = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final UUID STRATEGY = UUID.fromString("00000000-0000-0000-0000-000000000004");
    private static final UUID POSITION = UUID.fromString("00000000-0000-0000-0000-000000000005");
    private static final AccountingCurrency USD = new AccountingCurrency("USDT");
    private static final Instant T0 = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant T1 = T0.plusSeconds(1);
    private static final Instant T2 = T0.plusSeconds(2);

    private static BigDecimal d(String value) { return new BigDecimal(value); }

    private static Portfolio initial() { return Portfolio.initial(PORTFOLIO, USD, d("3000"), T0); }

    private static CapitalReservationTransition reserve(Portfolio portfolio, String amount) {
        return CapitalReservation.reserve(portfolio, RESERVATION, INTENT, STRATEGY, POSITION,
                USD, d(amount), T0);
    }

    private static void amount(BigDecimal actual, String expected) {
        assertEquals(0, actual.compareTo(d(expected)));
    }

    @Test void reserveIsExactAndCarriesStableIdentity() {
        var result = reserve(initial(), "2000.00");
        amount(result.portfolio().availableCapital(), "1000");
        amount(result.portfolio().frozenCapital(), "2000");
        amount(result.portfolio().positionCapital(), "0");
        amount(result.portfolio().costBasisCapital(), "3000");
        amount(result.portfolio().realizedPnL(), "0");
        assertEquals(1, result.portfolio().revision());
        var r = result.reservation();
        assertEquals(RESERVATION, r.reservationId());
        assertEquals(PORTFOLIO, r.portfolioId());
        assertEquals(INTENT, r.tradingIntentId());
        assertEquals(STRATEGY, r.strategyVersionId());
        assertEquals(POSITION, r.positionId());
        assertEquals(USD, r.accountingCurrency());
        assertEquals(CapitalReservationState.RESERVED, r.state());
        assertEquals(T0, r.createdAt());
        assertEquals(T0, r.updatedAt());
        assertEquals(0, r.revision());
        amount(r.remainingReservedAmount(), "2000");
        assertTrue(CapitalReservation.class.isRecord());
    }

    @Test void invalidInitialReserveRejectsWithoutChangingPortfolio() {
        var portfolio = initial();
        for (String value : new String[] {"0", "-1", "3000.01"}) {
            assertThrows(IllegalArgumentException.class, () -> reserve(portfolio, value));
        }
        assertThrows(IllegalArgumentException.class, () -> CapitalReservation.reserve(portfolio,
                RESERVATION, INTENT, STRATEGY, POSITION, new AccountingCurrency("EUR"), d("1"), T0));
        assertEquals(initial(), portfolio);
    }

    @Test void partialThenFullConsumePreservesBothFinancialIdentities() {
        var reserved = reserve(initial(), "2000");
        var partial = reserved.reservation().consume(reserved.portfolio(), d("1200.00"), T1);
        assertEquals(CapitalReservationState.PARTIALLY_CONSUMED, partial.reservation().state());
        amount(partial.reservation().remainingReservedAmount(), "800");
        amount(partial.portfolio().frozenCapital(), "800");
        amount(partial.portfolio().positionCapital(), "1200");
        var full = partial.reservation().consume(partial.portfolio(), d("800"), T2);
        assertEquals(CapitalReservationState.CONSUMED, full.reservation().state());
        amount(full.reservation().remainingReservedAmount(), "0");
        amount(full.portfolio().frozenCapital(), "0");
        amount(full.portfolio().positionCapital(), "2000");
        assertConserved(full);
        assertThrows(IllegalArgumentException.class,
                () -> full.reservation().release(full.portfolio(), d("1"), T2));
    }

    @Test void partialAndFullReleaseRestoreOnlyUnusedCapital() {
        var reserved = reserve(initial(), "2000");
        var partial = reserved.reservation().release(reserved.portfolio(), d("300"), T1);
        assertEquals(CapitalReservationState.RESERVED, partial.reservation().state());
        amount(partial.reservation().remainingReservedAmount(), "1700");
        amount(partial.portfolio().availableCapital(), "1300");
        var full = partial.reservation().release(partial.portfolio(), d("1700"), T2);
        assertEquals(CapitalReservationState.RELEASED, full.reservation().state());
        amount(full.portfolio().availableCapital(), "3000");
        amount(full.portfolio().frozenCapital(), "0");
        assertConserved(full);
        assertThrows(IllegalArgumentException.class,
                () -> full.reservation().consume(full.portfolio(), d("1"), T2));
    }

    @Test void mixedConsumeReleaseConservesReservationAndPortfolio() {
        var reserved = reserve(initial(), "2000");
        var consumed = reserved.reservation().consume(reserved.portfolio(), d("1200"), T1);
        var released = consumed.reservation().release(consumed.portfolio(), d("800.0"), T2);
        assertEquals(CapitalReservationState.RELEASED, released.reservation().state());
        amount(released.portfolio().availableCapital(), "1800");
        amount(released.portfolio().frozenCapital(), "0");
        amount(released.portfolio().positionCapital(), "1200");
        assertConserved(released);
        assertEquals(INTENT, released.reservation().tradingIntentId());
        assertEquals(STRATEGY, released.reservation().strategyVersionId());
        assertEquals(POSITION, released.reservation().positionId());
        assertEquals(T0, released.reservation().createdAt());
        assertEquals(T2, released.reservation().updatedAt());
        assertEquals(2, released.reservation().revision());
    }

    @Test void invalidTransitionsDoNotReturnChangedState() {
        var reserved = reserve(initial(), "2000");
        var other = Portfolio.initial(UUID.fromString("00000000-0000-0000-0000-000000000006"),
                USD, d("3000"), T0);
        for (String value : new String[] {"0", "-1", "2000.01"}) {
            assertThrows(IllegalArgumentException.class,
                    () -> reserved.reservation().consume(reserved.portfolio(), d(value), T1));
            assertThrows(IllegalArgumentException.class,
                    () -> reserved.reservation().release(reserved.portfolio(), d(value), T1));
        }
        assertThrows(IllegalArgumentException.class,
                () -> reserved.reservation().consume(other, d("1"), T1));
        var euro = new Portfolio(PORTFOLIO, new AccountingCurrency("EUR"), d("3000"),
                d("1000"), d("2000"), BigDecimal.ZERO, BigDecimal.ZERO, 1, T0, T0);
        assertThrows(IllegalArgumentException.class,
                () -> reserved.reservation().release(euro, d("1"), T1));
        assertThrows(IllegalArgumentException.class,
                () -> reserved.reservation().consume(reserved.portfolio(), d("1"), T0.minusSeconds(1)));
        assertEquals(CapitalReservationState.RESERVED, reserved.reservation().state());
        amount(reserved.portfolio().frozenCapital(), "2000");
    }

    @Test void recordRejectsInconsistentStateOrAmounts() {
        assertThrows(IllegalArgumentException.class, () -> new CapitalReservation(RESERVATION, PORTFOLIO,
                INTENT, STRATEGY, POSITION, USD, d("2000"), d("2000"), d("1200"), d("800"),
                CapitalReservationState.CONSUMED, T0, T1, 1));
        assertThrows(IllegalArgumentException.class, () -> new CapitalReservation(RESERVATION, PORTFOLIO,
                INTENT, STRATEGY, POSITION, USD, d("2000"), d("2000"), d("1200"), d("801"),
                CapitalReservationState.RELEASED, T0, T1, 1));
    }

    private static void assertConserved(CapitalReservationTransition transition) {
        var r = transition.reservation();
        amount(r.consumedAmount().add(r.releasedAmount()).add(r.remainingReservedAmount()), "2000");
        amount(transition.portfolio().costBasisCapital(), "3000");
        amount(transition.portfolio().initialCapital().add(transition.portfolio().realizedPnL()), "3000");
        amount(transition.portfolio().realizedPnL(), "0");
    }
}
