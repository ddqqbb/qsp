package architecturefixture.rules.market.domain;

import architecturefixture.rules.market.web.WebApi;
import architecturefixture.rules.infrastructure.TechnicalAdapter;
import jakarta.servlet.ServletRequest;
import org.jooq.DSLContext;

public class DomainType {
    private WebApi webApi;
    private ServletRequest servletRequest;
    private DSLContext jooq;
    private TechnicalAdapter infrastructure;
}
