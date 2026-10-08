package com.qsp.portfolio.api;

import java.util.List;

public record CapitalReservationPage(List<CapitalReservationView> items, String nextCursor) { }
