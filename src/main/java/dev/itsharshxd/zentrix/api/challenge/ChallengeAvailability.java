package dev.itsharshxd.zentrix.api.challenge;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * When a challenge is in play, for limited-time challenges such as a Halloween set. Outside its
 * window a challenge does not count, is not drawn into rotations and is listed only to players who
 * already made progress on it. Dates are days in the rotation's time zone, the reset time taken
 * as their start.
 *
 * <pre>{@code
 * available:
 *   from: 2026-10-25
 *   until: 2026-11-02
 *   days: [SATURDAY, SUNDAY]   # optional, only on these days
 *   event: halloween           # optional, only while this multiplier event applies
 * }</pre>
 *
 * @since 1.17.0
 */
public final class ChallengeAvailability {

    /** Always available. */
    public static final ChallengeAvailability ALWAYS = builder().build();

    private final LocalDate from;
    private final LocalDate until;
    private final Set<DayOfWeek> days;
    private final String event;

    private ChallengeAvailability(Builder builder) {
        this.from = builder.from;
        this.until = builder.until;
        this.days = builder.days.isEmpty() ? Set.of() : Set.copyOf(builder.days);
        this.event = builder.event;
    }

    @NotNull
    public static Builder builder() {
        return new Builder();
    }

    /** The first day the challenge is available, or null for no start. */
    @Nullable
    public LocalDate getFrom() {
        return from;
    }

    /** The last day the challenge is available, or null for no end. */
    @Nullable
    public LocalDate getUntil() {
        return until;
    }

    /** The days of the week it is available on; empty for every day. */
    @NotNull
    public Set<DayOfWeek> getDays() {
        return days;
    }

    /** A multiplier event under {@code multipliers.events} that must apply, or null. */
    @Nullable
    public String getEvent() {
        return event;
    }

    /** Whether the challenge is limited in any way. */
    public boolean isLimited() {
        return from != null || until != null || !days.isEmpty() || event != null;
    }

    /**
     * Whether a day falls in the dates and days. The event, which the server decides, is not
     * checked here.
     */
    public boolean includes(@NotNull LocalDate day) {
        if (from != null && day.isBefore(from)) return false;
        if (until != null && day.isAfter(until)) return false;
        return days.isEmpty() || days.contains(day.getDayOfWeek());
    }

    @NotNull
    public Builder toBuilder() {
        Builder builder = new Builder();
        builder.from = from;
        builder.until = until;
        builder.days.addAll(days);
        builder.event = event;
        return builder;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChallengeAvailability that)) return false;
        return Objects.equals(from, that.from) && Objects.equals(until, that.until) && days.equals(that.days)
                && Objects.equals(event, that.event);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, until, days, event);
    }

    /** Builds an availability window. */
    public static final class Builder {
        private LocalDate from;
        private LocalDate until;
        private final Set<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
        private String event;

        private Builder() {
        }

        @NotNull
        public Builder from(@Nullable LocalDate from) {
            this.from = from;
            return this;
        }

        @NotNull
        public Builder until(@Nullable LocalDate until) {
            this.until = until;
            return this;
        }

        @NotNull
        public Builder days(@NotNull Collection<DayOfWeek> days) {
            this.days.addAll(days);
            return this;
        }

        @NotNull
        public Builder event(@Nullable String event) {
            this.event = event == null || event.isBlank() ? null : event.trim().toLowerCase(java.util.Locale.ROOT);
            return this;
        }

        /** @throws IllegalStateException when the window ends before it starts */
        @NotNull
        public ChallengeAvailability build() {
            if (from != null && until != null && until.isBefore(from)) {
                throw new IllegalStateException("the availability ends (" + until + ") before it starts (" + from + ")");
            }
            return new ChallengeAvailability(this);
        }
    }
}
