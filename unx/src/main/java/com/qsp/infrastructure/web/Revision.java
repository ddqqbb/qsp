package com.qsp.infrastructure.web;

/** Optimistic resource revision, independent of transport identity and database IDs. */
public record Revision(long value) {

    public Revision {
        if (value < 0) {
            throw new InvalidRevisionException();
        }
    }
}
