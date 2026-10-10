package com.qsp.portfolio.application;

import com.qsp.portfolio.api.ExitFeeSnapshotTerms;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Length-delimited canonical encoding avoids separator collisions and decimal scale aliases. */
public final class ExitFeeSnapshotHash {
    private ExitFeeSnapshotHash() { }

    public static String of(ExitFeeSnapshotTerms terms) {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        append(digest, "QSP_EXIT_FEE_SNAPSHOT_V1");
        append(digest, terms.snapshotId());
        append(digest, terms.policyId());
        append(digest, terms.version());
        append(digest, terms.issuerId());
        append(digest, terms.sourceOwner());
        append(digest, terms.sourceFactId());
        append(digest, terms.issuanceProofId());
        append(digest, terms.captureId());
        append(digest, terms.executionMode());
        append(digest, terms.runScope());
        append(digest, terms.runIdentity());
        append(digest, terms.strategyVersionId());
        append(digest, terms.symbol());
        append(digest, terms.side());
        append(digest, terms.quoteCurrency());
        append(digest, terms.accountingCurrency());
        append(digest, terms.feeAsset());
        append(digest, terms.feeModel());
        append(digest, terms.quoteFeeRate() == null ? null :
                terms.quoteFeeRate().stripTrailingZeros().toPlainString());
        append(digest, terms.effectiveFrom());
        append(digest, terms.effectiveTo());
        append(digest, terms.issuedAt());
        append(digest, terms.sourceCapturedAt());
        return HexFormat.of().formatHex(digest.digest());
    }

    private static void append(MessageDigest digest, Object value) {
        if (value == null) {
            digest.update(ByteBuffer.allocate(4).putInt(-1).array());
        } else {
            byte[] bytes = value.toString().getBytes(StandardCharsets.UTF_8);
            digest.update(ByteBuffer.allocate(4).putInt(bytes.length).array());
            digest.update(bytes);
        }
    }
}
