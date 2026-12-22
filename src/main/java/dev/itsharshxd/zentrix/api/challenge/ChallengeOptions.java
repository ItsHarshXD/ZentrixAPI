package dev.itsharshxd.zentrix.api.challenge;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * One challenge's own settings in place of the server's: how its completion is told, how its
 * rewards are claimed, its fair-play limits and how its progress reads. Anything left unset takes
 * the server's setting.
 *
 * <pre>{@code
 * notifications:
 *   sound:
 *     sound: entity.ender_dragon.growl
 *     volume: 0.5
 *     pitch: 1.0
 *   message: "&6You did it!"
 * claim-mode: auto
 * anti-abuse:
 *   afk-seconds: 0
 *   same-victim-daily-cap: 1
 * multipliers: false
 * unit: "blocks"
 * progress-notify: [25, 50, 75]
 * }</pre>
 *
 * @since 1.17.0
 */
public final class ChallengeOptions {

    /** Every setting the server's. */
    public static final ChallengeOptions DEFAULT = builder().build();

    private final String sound;
    private final Double soundVolume;
    private final Double soundPitch;
    private final String message;
    private final Boolean autoClaim;
    private final int afkSeconds;
    private final Integer sameVictimCap;
    private final boolean multipliers;
    private final String unit;
    private final List<Integer> progressNotify;

    private ChallengeOptions(Builder builder) {
        this.sound = builder.sound;
        this.soundVolume = builder.soundVolume;
        this.soundPitch = builder.soundPitch;
        this.message = builder.message;
        this.autoClaim = builder.autoClaim;
        this.afkSeconds = builder.afkSeconds;
        this.sameVictimCap = builder.sameVictimCap;
        this.multipliers = builder.multipliers;
        this.unit = builder.unit;
        this.progressNotify = List.copyOf(builder.progressNotify);
    }

    @NotNull
    public static Builder builder() {
        return new Builder();
    }

    /**
     * The sound completing it outside a match plays, empty for none, or null for the server's. In a
     * match, every challenge plays the server's quiet in-match sound.
     */
    @Nullable
    public String getSound() {
        return sound;
    }

    /** The volume its {@linkplain #getSound() own sound} plays at, or null for that of the server's sound. */
    @Nullable
    public Double getSoundVolume() {
        return soundVolume;
    }

    /** The pitch its {@linkplain #getSound() own sound} plays at, or null for that of the server's sound. */
    @Nullable
    public Double getSoundPitch() {
        return soundPitch;
    }

    /**
     * A chat line sent on completion as well as the usual one - with the match recap when it is
     * completed in a match - or null for none.
     */
    @Nullable
    public String getMessage() {
        return message;
    }

    /** True to grant its rewards at once, false to wait for a claim, null for the server's claim mode. */
    @Nullable
    public Boolean getAutoClaim() {
        return autoClaim;
    }

    /**
     * Seconds without moving before its time-based objectives stop counting, {@code 0} to count
     * AFK players too, or {@code -1} for the server's setting.
     */
    public int getAfkSeconds() {
        return afkSeconds;
    }

    /** Kills of the same victim that count a day, {@code -1} for no limit, or null for the server's. */
    @Nullable
    public Integer getSameVictimCap() {
        return sameVictimCap;
    }

    /**
     * Whether game-type, arena, event, booster, streak and featured multipliers scale its rewards.
     * Default {@code true}.
     */
    public boolean isMultiplied() {
        return multipliers;
    }

    /** What its progress counts, such as {@code blocks}, shown after amounts; empty for nothing. */
    @NotNull
    public String getUnit() {
        return unit;
    }

    /** The percentages of its progress at which the player is told how far they are, lowest first. */
    @NotNull
    public List<Integer> getProgressNotify() {
        return progressNotify;
    }

    @NotNull
    public Builder toBuilder() {
        Builder builder = new Builder();
        builder.sound = sound;
        builder.soundVolume = soundVolume;
        builder.soundPitch = soundPitch;
        builder.message = message;
        builder.autoClaim = autoClaim;
        builder.afkSeconds = afkSeconds;
        builder.sameVictimCap = sameVictimCap;
        builder.multipliers = multipliers;
        builder.unit = unit;
        builder.progressNotify.addAll(progressNotify);
        return builder;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChallengeOptions that)) return false;
        return afkSeconds == that.afkSeconds && multipliers == that.multipliers
                && Objects.equals(sound, that.sound) && Objects.equals(soundVolume, that.soundVolume)
                && Objects.equals(soundPitch, that.soundPitch) && Objects.equals(message, that.message)
                && Objects.equals(autoClaim, that.autoClaim) && Objects.equals(sameVictimCap, that.sameVictimCap)
                && unit.equals(that.unit) && progressNotify.equals(that.progressNotify);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sound, soundVolume, soundPitch, message, autoClaim, afkSeconds, sameVictimCap, multipliers,
                unit, progressNotify);
    }

    /** Builds options. */
    public static final class Builder {
        private String sound;
        private Double soundVolume;
        private Double soundPitch;
        private String message;
        private Boolean autoClaim;
        private int afkSeconds = -1;
        private Integer sameVictimCap;
        private boolean multipliers = true;
        private String unit = "";
        private final TreeSet<Integer> progressNotify = new TreeSet<>();

        private Builder() {
        }

        /** The sound completing it outside a match plays; empty for none, null for the server's. */
        @NotNull
        public Builder sound(@Nullable String sound) {
            this.sound = sound == null ? null : sound.trim();
            return this;
        }

        /** The volume its own sound plays at, such as {@code 0.5}; null for that of the server's sound. */
        @NotNull
        public Builder soundVolume(@Nullable Double volume) {
            this.soundVolume = volume;
            return this;
        }

        /** The pitch its own sound plays at, from {@code 0.5} to {@code 2}; null for that of the server's sound. */
        @NotNull
        public Builder soundPitch(@Nullable Double pitch) {
            this.soundPitch = pitch;
            return this;
        }

        @NotNull
        public Builder message(@Nullable String message) {
            this.message = message == null || message.isEmpty() ? null : message;
            return this;
        }

        @NotNull
        public Builder autoClaim(@Nullable Boolean autoClaim) {
            this.autoClaim = autoClaim;
            return this;
        }

        /** {@code -1} for the server's, {@code 0} to count AFK players, or the seconds. */
        @NotNull
        public Builder afkSeconds(int afkSeconds) {
            if (afkSeconds < -1) {
                throw new IllegalArgumentException("afkSeconds must be -1 or more: " + afkSeconds);
            }
            this.afkSeconds = afkSeconds;
            return this;
        }

        /** Null for the server's, {@code -1} for no limit, or the kills a day. */
        @NotNull
        public Builder sameVictimCap(@Nullable Integer cap) {
            if (cap != null && cap < -1) {
                throw new IllegalArgumentException("A same-victim cap is -1 or more: " + cap);
            }
            this.sameVictimCap = cap;
            return this;
        }

        @NotNull
        public Builder multiplied(boolean multipliers) {
            this.multipliers = multipliers;
            return this;
        }

        @NotNull
        public Builder unit(@Nullable String unit) {
            this.unit = unit == null ? "" : unit.trim();
            return this;
        }

        /** Percentages from 1 to 99. */
        @NotNull
        public Builder progressNotify(@NotNull Collection<Integer> percentages) {
            for (Integer percentage : percentages) {
                if (percentage == null || percentage < 1 || percentage > 99) {
                    throw new IllegalArgumentException("A progress percentage is from 1 to 99: " + percentage);
                }
                progressNotify.add(percentage);
            }
            return this;
        }

        @NotNull
        public ChallengeOptions build() {
            return new ChallengeOptions(this);
        }
    }
}
