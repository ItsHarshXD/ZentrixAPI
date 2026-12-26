package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.challenge.ChallengeSet;
import dev.itsharshxd.zentrix.api.events.ZentrixEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called when a set's challenges are drawn, for a new period or a forced redraw, before the draw
 * is saved. Change {@link #getSelection()} to put other challenges in the set: ones that do not
 * exist, are turned off, appear twice or are in another current set are dropped, as is anything
 * past a set's most challenges.
 *
 * <p>Servers sharing a database share each draw, so this is called on the server that makes it.
 * When two make it at the same moment, one draw is kept and the other server takes it over.
 *
 * @since 1.17.0
 */
public final class ChallengeSetDrawEvent extends ZentrixEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final ChallengeSet set;
    private final LocalDate until;
    private final boolean redraw;
    private final List<String> selection;

    /**
     * @param until  the day the set changes again, or null when it never does
     * @param redraw whether an administrator or addon asked for it, rather than a period starting
     */
    public ChallengeSetDrawEvent(@NotNull ChallengeSet set, @Nullable LocalDate until, boolean redraw,
                                 @NotNull List<String> selection) {
        super(false);
        this.set = Objects.requireNonNull(set, "set");
        this.until = until;
        this.redraw = redraw;
        this.selection = new ArrayList<>(selection);
    }

    @NotNull
    public ChallengeSet getSet() {
        return set;
    }

    /** The day the set changes again, at the server's reset time; empty when it never does. */
    @NotNull
    public Optional<LocalDate> getUntil() {
        return Optional.ofNullable(until);
    }

    /** Whether an administrator or addon asked for the draw, rather than a new period starting. */
    public boolean isRedraw() {
        return redraw;
    }

    /** The challenge IDs drawn, in the set's order; change it to draw others. */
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
