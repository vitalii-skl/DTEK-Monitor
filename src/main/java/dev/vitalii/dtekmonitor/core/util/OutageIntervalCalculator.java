package dev.vitalii.dtekmonitor.core.util;

import dev.vitalii.dtekmonitor.core.enums.PowerStatus;
import lombok.experimental.UtilityClass;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@UtilityClass
public class OutageIntervalCalculator {

    private static final int HOURS_PER_DAY = 24;
    private static final int SLOTS_PER_DAY = HOURS_PER_DAY * 2;


    public Summary calculate(@Nullable Map<String, PowerStatus> hours) {
        if (hours == null || hours.isEmpty()) {
            return Summary.EMPTY;
        }

        final SlotState[] slots = new SlotState[SLOTS_PER_DAY];
        Arrays.fill(slots, SlotState.NONE);

        boolean hasKnownStatus = false;
        int outageSlots = 0;
        int possibleOutageSlots = 0;

        for (int hour = 0; hour < HOURS_PER_DAY; hour++) {
            final String key = String.format("%02d:00", hour);
            final PowerStatus rawStatus = hours.get(key);
            final PowerStatus status = rawStatus != null ? rawStatus : PowerStatus.UNKNOWN;

            if (status != PowerStatus.UNKNOWN) {
                hasKnownStatus = true;
            }

            final int firstHalf = hour * 2;
            final int secondHalf = firstHalf + 1;

            switch (status) {
                case OUTAGE -> {
                    slots[firstHalf] = SlotState.OUTAGE;
                    slots[secondHalf] = SlotState.OUTAGE;
                    outageSlots += 2;
                }
                case OUTAGE_FIRST_HALF -> {
                    slots[firstHalf] = SlotState.OUTAGE;
                    outageSlots++;
                }
                case OUTAGE_SECOND_HALF -> {
                    slots[secondHalf] = SlotState.OUTAGE;
                    outageSlots++;
                }
                case POSSIBLE_OUTAGE -> {
                    slots[firstHalf] = SlotState.POSSIBLE_OUTAGE;
                    slots[secondHalf] = SlotState.POSSIBLE_OUTAGE;
                    possibleOutageSlots += 2;
                }
                case POSSIBLE_OUTAGE_FIRST_HALF -> {
                    slots[firstHalf] = SlotState.POSSIBLE_OUTAGE;
                    possibleOutageSlots++;
                }
                case POSSIBLE_OUTAGE_SECOND_HALF -> {
                    slots[secondHalf] = SlotState.POSSIBLE_OUTAGE;
                    possibleOutageSlots++;
                }
                case AVAILABLE, UNKNOWN -> {
                    // noop
                }
            }
        }

        return new Summary(
                mergeSlots(slots),
                Duration.ofMinutes(outageSlots * 30L),
                Duration.ofMinutes(possibleOutageSlots * 30L),
                hasKnownStatus
        );
    }

    private List<Interval> mergeSlots(SlotState[] slots) {
        final List<Interval> intervals = new ArrayList<>();

        SlotState active = SlotState.NONE;
        int start = 0;

        for (int i = 0; i <= slots.length; i++) {
            final SlotState current = i < slots.length ? slots[i] : SlotState.NONE;

            if (current != active) {
                if (active != SlotState.NONE) {
                    final IntervalType type = active == SlotState.POSSIBLE_OUTAGE
                            ? IntervalType.POSSIBLE_OUTAGE
                            : IntervalType.OUTAGE;
                    intervals.add(new Interval(formatSlot(start), formatSlot(i), type));
                }
                active = current;
                start = i;
            }
        }

        return List.copyOf(intervals);
    }

    private String formatSlot(int slotIndex) {
        final int totalMinutes = slotIndex * 30;

        return String.format("%02d:%02d", totalMinutes / 60, totalMinutes % 60);
    }

    public enum IntervalType {
        OUTAGE,
        POSSIBLE_OUTAGE
    }

    public record Interval(
            String start,
            String end,
            IntervalType type
    ) {
        public String formattedRange() {
            return start + "–" + end;
        }
    }

    public record Summary(
            List<Interval> intervals,
            Duration totalOutage,
            Duration totalPossibleOutage,
            boolean hasKnownStatus
    ) {
        public static final Summary EMPTY = new Summary(List.of(), Duration.ZERO, Duration.ZERO, false);

        public boolean hasOutages() {
            return !totalOutage.isZero();
        }

        public boolean hasPossibleOutages() {
            return !totalPossibleOutage.isZero();
        }
    }

    private enum SlotState {
        NONE,
        OUTAGE,
        POSSIBLE_OUTAGE
    }
}
