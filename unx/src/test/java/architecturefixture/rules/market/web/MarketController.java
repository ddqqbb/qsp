package architecturefixture.rules.market.web;

import architecturefixture.rules.market.internal.RepositoryAdapter;
import architecturefixture.rules.market.domain.DomainType;
import org.jooq.DSLContext;

public class MarketController {
    private RepositoryAdapter repository;
    private DSLContext sql;
    private DomainType domain;
}
