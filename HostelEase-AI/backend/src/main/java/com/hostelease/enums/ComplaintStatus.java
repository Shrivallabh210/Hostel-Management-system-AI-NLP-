package com.hostelease.enums;
import java.util.*;
public enum ComplaintStatus {
    SUBMITTED, ACKNOWLEDGED, IN_PROGRESS, RESOLVED, REJECTED, REOPENED;

    private static final Map<ComplaintStatus, Set<ComplaintStatus>> NEXT = Map.of(
        SUBMITTED, EnumSet.of(ACKNOWLEDGED, REJECTED),
        ACKNOWLEDGED, EnumSet.of(IN_PROGRESS, REJECTED),
        IN_PROGRESS, EnumSet.of(RESOLVED, REJECTED),
        RESOLVED, EnumSet.of(REOPENED),
        REJECTED, EnumSet.of(REOPENED),
        REOPENED, EnumSet.of(ACKNOWLEDGED, IN_PROGRESS, REJECTED));

    public boolean canMoveTo(ComplaintStatus target) { return NEXT.get(this).contains(target); }
}
