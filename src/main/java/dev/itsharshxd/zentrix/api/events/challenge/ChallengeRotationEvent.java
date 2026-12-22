package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.challenge.RotationType;
import dev.itsharshxd.zentrix.api.events.ZentrixEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a rotation draws its set for a period, on the first use of that period on this
 * server, and again after an administrator forces a new draw. Change {@link #getSelection()} to
 * put other challenges in rotation: IDs of challenges that do not exist, or appear twice, are
 * dropped. Every server sharing a network should make the same change, or their sets differ.
 *
 * <p>While listeners run, {@code ChallengeService#getRotation(type)} for this rotation answers the
 * set as drawn, before any listener's change, and draws nothing again; a player's slots in it are
 * not drawn until the event is over. Read {@link #getSelection()} for the set as it stands.
 *
 * @since 1.17.0
 */
public final class ChallengeRotationEvent extends ZentrixEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final RotationType type;
    private final String period;
    private final List<String> selection;

    public ChallengeRotationEvent(@NotNull RotationType type, @NotNull String period,
                                  @NotNull List<String> selection) {
        super(false);
        this.type = Objects.requireNonNull(type, "type");
        this.period = Objects.requireNonNull(period, "period");
        this.selection = new ArrayList<>(selection);
    }

    @NotNull
    public RotationType getType() {
        return type;
    }

    /** The period drawn for, such as {@code 2026-11-28} or {@code 2026-W48}, with any forced redraw appended. */
    @NotNull
    public String getPeriod() {
        return period;
    }

    /** The challenge IDs drawn, in slot order; change it to draw others. */
    @NotNull
    public List<String> getSelection() {
        return selection;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
