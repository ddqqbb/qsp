-- One durable logical Order per admitted execution request. No exchange call is made here.
CREATE TABLE order_record (
    id UUID PRIMARY KEY,
    execution_request_id UUID NOT NULL UNIQUE REFERENCES execution_request(id),
    trading_intent_id UUID NOT NULL REFERENCES trading_intent(id),
    portfolio_id UUID NOT NULL,
    position_id UUID NOT NULL,
    strategy_version_id UUID NOT NULL,
    symbol VARCHAR(64) NOT NULL,
    side VARCHAR(4) NOT NULL,
    order_type VARCHAR(6) NOT NULL,
    execution_mode VARCHAR(16) NOT NULL,
    client_order_id VARCHAR(36) NOT NULL UNIQUE,
    requested_quantity NUMERIC,
    requested_quote_amount NUMERIC,
    resolved_quantity NUMERIC,
    normalized_quantity NUMERIC NOT NULL,
    normalized_price NUMERIC,
    exchange_order_id VARCHAR(128),
    status VARCHAR(20) NOT NULL,
    reconciliation_status VARCHAR(16) NOT NULL,
    reconciliation_reason VARCHAR(48) NOT NULL,
    executed_quantity NUMERIC NOT NULL,
    cumulative_quote_amount NUMERIC NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    submitting_at TIMESTAMPTZ,
    submitted_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    last_exchange_update_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ NOT NULL,
    revision BIGINT NOT NULL,
    CONSTRAINT order_status_ck CHECK (status IN ('CREATED','SUBMITTING','SUBMITTED',
        'PARTIALLY_FILLED','FILLED','CANCEL_PENDING','CANCELLED','REJECTED','EXPIRED','FAILED','UNKNOWN')),
    CONSTRAINT order_reconciliation_ck CHECK (
        reconciliation_status IN ('NOT_REQUIRED','PENDING','MATCHED','MISMATCH') AND
        reconciliation_status <> 'MATCHED' AND
        reconciliation_reason IN ('NONE','SUBMISSION_OUTCOME_UNKNOWN','EXTERNAL_EXECUTION_UNVERIFIED',
            'LOCAL_FILL_INCOMPLETE','EXTERNAL_FACT_CONFLICT') AND
        ((reconciliation_status = 'NOT_REQUIRED' AND reconciliation_reason = 'NONE') OR
         (reconciliation_status <> 'NOT_REQUIRED' AND reconciliation_reason <> 'NONE')) AND
        (status <> 'UNKNOWN' OR (reconciliation_status = 'PENDING' AND
            reconciliation_reason = 'SUBMISSION_OUTCOME_UNKNOWN')) AND
        (executed_quantity = 0 OR reconciliation_status IN ('PENDING','MISMATCH')) AND
        (reconciliation_status <> 'MISMATCH' OR reconciliation_reason = 'LOCAL_FILL_INCOMPLETE')),
    CONSTRAINT order_amount_ck CHECK (normalized_quantity > 0 AND
        executed_quantity >= 0 AND executed_quantity <= normalized_quantity AND
        cumulative_quote_amount >= 0 AND
        (status <> 'PARTIALLY_FILLED' OR
            (executed_quantity > 0 AND executed_quantity < normalized_quantity)) AND
        (status <> 'FILLED' OR executed_quantity = normalized_quantity) AND
        (requested_quantity IS NULL OR requested_quantity > 0) AND
        (requested_quote_amount IS NULL OR requested_quote_amount > 0) AND
        (resolved_quantity IS NULL OR resolved_quantity > 0) AND
        (normalized_price IS NULL OR normalized_price > 0)),
    CONSTRAINT order_time_ck CHECK (updated_at >= created_at AND
        (submitting_at IS NULL OR submitting_at >= created_at) AND
        (submitted_at IS NULL OR submitted_at >= created_at) AND
        (completed_at IS NULL OR completed_at >= created_at) AND
        (last_exchange_update_at IS NULL OR last_exchange_update_at >= created_at)),
    CONSTRAINT order_revision_ck CHECK (revision >= 0),
    CONSTRAINT order_client_id_ck CHECK (client_order_id =
        'qsp-' || replace(execution_request_id::text, '-', '')),
    CONSTRAINT order_exchange_id_ck CHECK (exchange_order_id IS NULL OR
        (exchange_order_id <> '' AND exchange_order_id = btrim(exchange_order_id)))
);

CREATE INDEX order_record_portfolio_idx ON order_record (portfolio_id, created_at DESC, id DESC);

CREATE FUNCTION order_record_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE source_request execution_request%ROWTYPE;
        source_intent trading_intent%ROWTYPE;
BEGIN
    IF TG_OP = 'UPDATE' THEN
        IF NEW.id IS DISTINCT FROM OLD.id OR NEW.execution_request_id IS DISTINCT FROM OLD.execution_request_id
           OR NEW.trading_intent_id IS DISTINCT FROM OLD.trading_intent_id
           OR NEW.portfolio_id IS DISTINCT FROM OLD.portfolio_id
           OR NEW.position_id IS DISTINCT FROM OLD.position_id
           OR NEW.strategy_version_id IS DISTINCT FROM OLD.strategy_version_id
           OR NEW.symbol IS DISTINCT FROM OLD.symbol OR NEW.side IS DISTINCT FROM OLD.side
           OR NEW.order_type IS DISTINCT FROM OLD.order_type
           OR NEW.execution_mode IS DISTINCT FROM OLD.execution_mode
           OR NEW.client_order_id IS DISTINCT FROM OLD.client_order_id
           OR NEW.requested_quantity IS DISTINCT FROM OLD.requested_quantity
           OR NEW.requested_quote_amount IS DISTINCT FROM OLD.requested_quote_amount
           OR NEW.resolved_quantity IS DISTINCT FROM OLD.resolved_quantity
           OR NEW.normalized_quantity IS DISTINCT FROM OLD.normalized_quantity
           OR NEW.normalized_price IS DISTINCT FROM OLD.normalized_price
           OR (OLD.exchange_order_id IS NOT NULL AND NEW.exchange_order_id IS DISTINCT FROM OLD.exchange_order_id)
           OR NEW.revision <> OLD.revision + 1
           OR NEW.updated_at < OLD.updated_at
           OR NEW.executed_quantity < OLD.executed_quantity
           OR NEW.cumulative_quote_amount < OLD.cumulative_quote_amount
           OR (OLD.last_exchange_update_at IS NOT NULL AND
               NEW.last_exchange_update_at < OLD.last_exchange_update_at)
           OR (OLD.submitting_at IS NOT NULL AND NEW.submitting_at IS DISTINCT FROM OLD.submitting_at)
           OR (OLD.submitted_at IS NOT NULL AND NEW.submitted_at IS DISTINCT FROM OLD.submitted_at)
           OR (OLD.completed_at IS NOT NULL AND NEW.completed_at IS DISTINCT FROM OLD.completed_at)
           OR (OLD.status IN ('FILLED','CANCELLED','REJECTED','EXPIRED','FAILED') AND NEW.status <> OLD.status)
           OR (OLD.status = 'CREATED' AND NEW.status NOT IN ('CREATED','SUBMITTING','FAILED'))
           OR (OLD.status = 'SUBMITTING' AND NEW.status NOT IN
                ('SUBMITTING','SUBMITTED','PARTIALLY_FILLED','FILLED','REJECTED','UNKNOWN','FAILED'))
           OR (OLD.status = 'SUBMITTED' AND NEW.status NOT IN
                ('SUBMITTED','PARTIALLY_FILLED','FILLED','CANCEL_PENDING','CANCELLED','EXPIRED','UNKNOWN'))
           OR (OLD.status = 'PARTIALLY_FILLED' AND NEW.status NOT IN
                ('PARTIALLY_FILLED','FILLED','CANCEL_PENDING','CANCELLED','EXPIRED','UNKNOWN'))
           OR (OLD.status = 'CANCEL_PENDING' AND NEW.status NOT IN
                ('CANCEL_PENDING','CANCELLED','FILLED','PARTIALLY_FILLED','UNKNOWN'))
           OR (OLD.status = 'UNKNOWN' AND NEW.status NOT IN
                ('UNKNOWN','SUBMITTED','PARTIALLY_FILLED','FILLED','REJECTED','CANCELLED','EXPIRED')) THEN
            RAISE EXCEPTION 'order immutable identity or monotonic state violated';
        END IF;
        RETURN NEW;
    END IF;
    SELECT * INTO source_request FROM execution_request WHERE id = NEW.execution_request_id FOR UPDATE;
    IF NOT FOUND THEN RAISE EXCEPTION 'order requires persisted request'; END IF;
    SELECT * INTO source_intent FROM trading_intent WHERE id = source_request.trading_intent_id FOR UPDATE;
    IF NOT FOUND OR source_request.state <> 'PREPARED' OR source_intent.state <> 'RESERVED'
       OR source_intent.id <> NEW.trading_intent_id
       OR source_intent.portfolio_id <> NEW.portfolio_id
       OR source_intent.strategy_version_id <> NEW.strategy_version_id
       OR source_intent.symbol <> NEW.symbol OR source_intent.execution_mode <> NEW.execution_mode
       OR source_request.trading_intent_id <> NEW.trading_intent_id
       OR source_request.portfolio_id <> NEW.portfolio_id
       OR source_request.position_id <> NEW.position_id
       OR source_request.symbol <> NEW.symbol OR source_request.side <> NEW.side
       OR source_request.order_type <> NEW.order_type
       OR source_request.execution_mode <> NEW.execution_mode
       OR source_request.client_order_id <> NEW.client_order_id
       OR source_request.requested_quantity IS DISTINCT FROM NEW.requested_quantity
       OR source_request.requested_quote_amount IS DISTINCT FROM NEW.requested_quote_amount
       OR source_request.resolved_quantity IS DISTINCT FROM NEW.resolved_quantity
       OR source_request.normalized_quantity IS DISTINCT FROM NEW.normalized_quantity
       OR source_request.normalized_price IS DISTINCT FROM NEW.normalized_price
       OR source_intent.requested_quantity IS DISTINCT FROM NEW.requested_quantity
       OR source_intent.requested_quote_amount IS DISTINCT FROM NEW.requested_quote_amount
       OR (source_intent.action = 'OPEN_POSITION' AND NEW.side <> 'BUY')
       OR (source_intent.action = 'CLOSE_POSITION' AND
           (NEW.side <> 'SELL' OR source_intent.target_position_id <> NEW.position_id))
       OR NEW.created_at < source_request.created_at
       OR NEW.status <> 'CREATED' OR NEW.reconciliation_status <> 'NOT_REQUIRED'
       OR NEW.reconciliation_reason <> 'NONE' OR NEW.revision <> 0
       OR NEW.exchange_order_id IS NOT NULL OR NEW.executed_quantity <> 0
       OR NEW.cumulative_quote_amount <> 0 OR NEW.submitting_at IS NOT NULL
       OR NEW.submitted_at IS NOT NULL OR NEW.completed_at IS NOT NULL
       OR NEW.last_exchange_update_at IS NOT NULL OR NEW.updated_at <> NEW.created_at THEN
        RAISE EXCEPTION 'order requires exact admitted request and intent snapshot';
    END IF;
    RETURN NEW;
END $$;

CREATE TRIGGER order_record_insert_guard BEFORE INSERT ON order_record
    FOR EACH ROW EXECUTE FUNCTION order_record_guard();
CREATE TRIGGER order_record_update_guard BEFORE UPDATE ON order_record
    FOR EACH ROW EXECUTE FUNCTION order_record_guard();
