package com.qsp.strategy.internal.version;

import static com.qsp.infrastructure.jooq.generated.tables.Strategy.STRATEGY;
import static com.qsp.infrastructure.jooq.generated.tables.StrategyConfigSnapshot.STRATEGY_CONFIG_SNAPSHOT;
import static com.qsp.infrastructure.jooq.generated.tables.StrategyVersion.STRATEGY_VERSION;

import com.qsp.strategy.application.StrategyVersionRepository;
import com.qsp.strategy.domain.context.StrategyConfig;
import com.qsp.strategy.domain.context.StrategyConfigSnapshot;
import com.qsp.strategy.domain.version.CreatorIdentity;
import com.qsp.strategy.domain.version.CreatorType;
import com.qsp.strategy.domain.version.Sha256Hash;
import com.qsp.strategy.domain.version.Strategy;
import com.qsp.strategy.domain.version.StrategyCanonicalJson;
import com.qsp.strategy.domain.version.StrategyStatus;
import com.qsp.strategy.domain.version.StrategyVersion;
import com.qsp.strategy.domain.version.StrategyVersionStatus;
import com.qsp.strategy.domain.version.VersionNumber;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;
import org.jooq.JSONB;
import org.jooq.impl.DSL;

/** PostgreSQL adapter; no generated record leaves this package. */
public final class JooqStrategyVersionRepository implements StrategyVersionRepository {
    private final DSLContext dsl;
    public JooqStrategyVersionRepository(DSLContext dsl) { this.dsl = Objects.requireNonNull(dsl); }

    @Override public void insertStrategy(Strategy value) {
        dsl.insertInto(STRATEGY).set(STRATEGY.ID, value.strategyId()).set(STRATEGY.NAME, value.name())
                .set(STRATEGY.DESCRIPTION, value.description()).set(STRATEGY.STATUS, value.status().name())
                .set(STRATEGY.CURRENT_CHAMPION_VERSION_ID, value.currentChampionVersionId().orElse(null))
                .set(STRATEGY.CREATED_AT, at(value.createdAt()))
                .set(STRATEGY.UPDATED_AT, at(value.updatedAt())).execute();
    }

    @Override public LockedStrategy lockStrategy(UUID id) {
        var row = dsl.selectFrom(STRATEGY).where(STRATEGY.ID.eq(id)).forUpdate().fetchOne();
        if (row == null) throw new IllegalStateException("Strategy not found");
        return new LockedStrategy(strategy(row), row.getRowVersion());
    }

    @Override public Optional<Strategy> findStrategy(UUID id) {
        var row = dsl.selectFrom(STRATEGY).where(STRATEGY.ID.eq(id)).fetchOne();
        return Optional.ofNullable(row).map(JooqStrategyVersionRepository::strategy);
    }

    @Override public List<Strategy> listStrategies() {
        return dsl.selectFrom(STRATEGY).orderBy(STRATEGY.ID).fetch().stream()
                .map(JooqStrategyVersionRepository::strategy).toList();
    }

    private static Strategy strategy(com.qsp.infrastructure.jooq.generated.tables.records.StrategyRecord row) {
        return new Strategy(row.getId(), row.getName(), row.getDescription(), StrategyStatus.valueOf(row.getStatus()),
                Optional.ofNullable(row.getCurrentChampionVersionId()), row.getCreatedAt().toInstant(),
                row.getUpdatedAt().toInstant());
    }

    @Override public int nextVersionNumber(UUID strategyId) {
        Integer maximum = dsl.select(DSL.max(STRATEGY_VERSION.VERSION_NUMBER)).from(STRATEGY_VERSION)
                .where(STRATEGY_VERSION.STRATEGY_ID.eq(strategyId)).fetchOne(0, Integer.class);
        return maximum == null ? 1 : Math.addExact(maximum, 1);
    }

    @Override public void insertDraft(StrategyVersion value, StrategyConfig config) {
        if (value.status() != StrategyVersionStatus.DRAFT) throw new IllegalArgumentException("Draft required");
        dsl.insertInto(STRATEGY_VERSION).set(STRATEGY_VERSION.ID, value.strategyVersionId())
                .set(STRATEGY_VERSION.STRATEGY_ID, value.strategyId())
                .set(STRATEGY_VERSION.VERSION_NUMBER, value.version().value())
                .set(STRATEGY_VERSION.STATUS, StrategyVersionStatus.DRAFT.name())
                .set(STRATEGY_VERSION.DEFINITION_JSON,
                        JSONB.jsonb(StrategyCanonicalJson.definition(value, config)))
                .set(STRATEGY_VERSION.DRAFT_SNAPSHOT_ID, value.configSnapshotId())
                .set(STRATEGY_VERSION.CODE_REVISION, value.codeRevision().orElse(null))
                .set(STRATEGY_VERSION.CREATOR_TYPE, value.createdBy().type().name())
                .set(STRATEGY_VERSION.CREATOR_ID, value.createdBy().creatorId())
                .set(STRATEGY_VERSION.CREATED_AT, at(value.createdAt())).execute();
    }

    @Override public StrategyVersion loadVersion(UUID id) {
        return findVersion(id).orElseThrow(() -> new IllegalStateException("StrategyVersion not found"));
    }

    @Override public Optional<StrategyVersion> findVersion(UUID id) {
        var row = dsl.selectFrom(STRATEGY_VERSION).where(STRATEGY_VERSION.ID.eq(id)).fetchOne();
        if (row == null) return Optional.empty();
        var parsed = StrategyDefinitionJson.parse(row.getDefinitionJson().data());
        return Optional.of(new StrategyVersion(row.getId(), row.getStrategyId(), new VersionNumber(row.getVersionNumber()),
                StrategyVersionStatus.valueOf(row.getStatus()), parsed.indicators(), parsed.signal(), parsed.exit(),
                row.getDraftSnapshotId(), Optional.ofNullable(row.getDefinitionHash()).map(Sha256Hash::new),
                Optional.ofNullable(row.getCodeRevision()),
                new CreatorIdentity(CreatorType.valueOf(row.getCreatorType()), row.getCreatorId()),
                row.getCreatedAt().toInstant(), parsed.schemaVersion()));
    }

    @Override public StrategyConfig loadConfig(UUID versionId) {
        var row = dsl.select(STRATEGY_VERSION.DEFINITION_JSON).from(STRATEGY_VERSION)
                .where(STRATEGY_VERSION.ID.eq(versionId)).fetchOne();
        if (row == null) throw new IllegalStateException("StrategyVersion not found");
        return StrategyDefinitionJson.parse(row.value1().data()).config();
    }

    @Override public void replaceDraft(StrategyVersion value, StrategyConfig config) {
        int changed = dsl.update(STRATEGY_VERSION)
                .set(STRATEGY_VERSION.DEFINITION_JSON,
                        JSONB.jsonb(StrategyCanonicalJson.definition(value, config)))
                .set(STRATEGY_VERSION.CODE_REVISION, value.codeRevision().orElse(null))
                .where(STRATEGY_VERSION.ID.eq(value.strategyVersionId()))
                .and(STRATEGY_VERSION.STATUS.eq(StrategyVersionStatus.DRAFT.name())).execute();
        if (changed != 1) throw new IllegalStateException("Draft edit conflict");
    }

    @Override public void freeze(StrategyVersion frozen, StrategyConfigSnapshot snapshot, Instant frozenAt) {
        if (frozen.status() != StrategyVersionStatus.CANDIDATE
                || !snapshot.strategyVersionId().equals(frozen.strategyVersionId())
                || !snapshot.configSnapshotId().equals(frozen.configSnapshotId()))
            throw new IllegalArgumentException("Invalid freeze pair");
        dsl.insertInto(STRATEGY_CONFIG_SNAPSHOT)
                .set(STRATEGY_CONFIG_SNAPSHOT.ID, snapshot.configSnapshotId())
                .set(STRATEGY_CONFIG_SNAPSHOT.STRATEGY_VERSION_ID, snapshot.strategyVersionId())
                .set(STRATEGY_CONFIG_SNAPSHOT.SCHEMA_VERSION, snapshot.schemaVersion())
                .set(STRATEGY_CONFIG_SNAPSHOT.CONFIG_JSON,
                        JSONB.jsonb(StrategyCanonicalJson.config(snapshot.schemaVersion(), snapshot.config())))
                .set(STRATEGY_CONFIG_SNAPSHOT.CONFIG_HASH, snapshot.configHash().orElseThrow().hex())
                .set(STRATEGY_CONFIG_SNAPSHOT.CREATED_AT, at(snapshot.createdAt()))
                .set(STRATEGY_CONFIG_SNAPSHOT.CREATOR_TYPE, snapshot.createdBy().type().name())
                .set(STRATEGY_CONFIG_SNAPSHOT.CREATOR_ID, snapshot.createdBy().creatorId()).execute();
        int changed = dsl.update(STRATEGY_VERSION)
                .set(STRATEGY_VERSION.STATUS, StrategyVersionStatus.CANDIDATE.name())
                .set(STRATEGY_VERSION.CONFIG_SNAPSHOT_ID, snapshot.configSnapshotId())
                .set(STRATEGY_VERSION.DEFINITION_HASH, frozen.definitionHash().orElseThrow().hex())
                .set(STRATEGY_VERSION.FROZEN_AT, at(frozenAt))
                .where(STRATEGY_VERSION.ID.eq(frozen.strategyVersionId()))
                .and(STRATEGY_VERSION.STATUS.eq(StrategyVersionStatus.DRAFT.name())).execute();
        if (changed != 1) throw new IllegalStateException("Candidate freeze conflict");
    }

    @Override public void transition(UUID versionId, StrategyVersionStatus expected,
            StrategyVersionStatus target, Instant at) {
        int changed = dsl.update(STRATEGY_VERSION).set(STRATEGY_VERSION.STATUS, target.name())
                .set(STRATEGY_VERSION.RETIRED_AT,
                        target == StrategyVersionStatus.RETIRED ? at(at) : null)
                .where(STRATEGY_VERSION.ID.eq(versionId))
                .and(STRATEGY_VERSION.STATUS.eq(expected.name())).execute();
        if (changed != 1) throw new IllegalStateException("Lifecycle conflict");
    }

    @Override public void setChampion(UUID strategyId, UUID championId, Instant at) {
        int changed = dsl.update(STRATEGY).set(STRATEGY.CURRENT_CHAMPION_VERSION_ID, championId)
                .set(STRATEGY.UPDATED_AT, at(at))
                .set(STRATEGY.ROW_VERSION, STRATEGY.ROW_VERSION.plus(1L))
                .where(STRATEGY.ID.eq(strategyId)).execute();
        if (changed != 1) throw new IllegalStateException("Strategy not found");
    }

    @Override public Optional<StrategyVersion> currentChampion(UUID strategyId) {
        var id = dsl.select(STRATEGY_VERSION.ID).from(STRATEGY_VERSION)
                .where(STRATEGY_VERSION.STRATEGY_ID.eq(strategyId))
                .and(STRATEGY_VERSION.STATUS.eq(StrategyVersionStatus.CHAMPION.name()))
                .fetchOne(STRATEGY_VERSION.ID);
        return Optional.ofNullable(id).map(this::loadVersion);
    }

    @Override public Optional<StrategyConfigSnapshot> findSnapshot(UUID versionId) {
        var row = dsl.selectFrom(STRATEGY_CONFIG_SNAPSHOT)
                .where(STRATEGY_CONFIG_SNAPSHOT.STRATEGY_VERSION_ID.eq(versionId)).fetchOne();
        if (row == null) return Optional.empty();
        var config = StrategyDefinitionJson.parseConfig(row.getConfigJson().data());
        if (!StrategyCanonicalJson.hash(StrategyCanonicalJson.config(row.getSchemaVersion(), config))
                .hex().equals(row.getConfigHash()))
            throw new IllegalStateException("ConfigSnapshot hash mismatch");
        return Optional.of(new StrategyConfigSnapshot(row.getId(), row.getStrategyVersionId(), row.getSchemaVersion(),
                config, Optional.of(new Sha256Hash(row.getConfigHash())), row.getCreatedAt().toInstant(),
                new CreatorIdentity(CreatorType.valueOf(row.getCreatorType()), row.getCreatorId())));
    }

    private static OffsetDateTime at(Instant instant) { return OffsetDateTime.ofInstant(instant, ZoneOffset.UTC); }
}
