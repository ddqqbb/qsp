package com.qsp.infrastructure.web;

/** Initial cursor-list bound; individual endpoints may choose a smaller policy. */
public record PageSize(int value) {

    public static final int DEFAULT = 50;
    public static final int MAX = 200;

    public PageSize {
        if (value < 1 || value > MAX) {
            throw new InvalidPageSizeException();
        }
    }

    public static PageSize of(Integer requested) {
        int value = requested == null ? DEFAULT : requested;
        return new PageSize(value);
    }
}
