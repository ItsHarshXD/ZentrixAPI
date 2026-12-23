package dev.itsharshxd.zentrix.api.events.settings;

import dev.itsharshxd.zentrix.api.events.ZentrixEvent;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called after an editable {@code settings.yml} value was changed - in the settings menu or
 * through {@code SettingsService#set} - saved and applied to the running server.
 *
 * <p>A notification. Values are as stored; {@link org.bukkit.Location}s are the stored objects, so
 * copy them before changing them.
 *
 * <p>A setting whose path was renamed fires twice for one change: with its current path, then with
 * the former one, for addons that still compare against it. A listener that handles every change,
 * such as an audit log, should skip the second:
 * <pre>{@code
 * if (event.isFormerPath()) return;
 * }</pre>
 *
 * <p>Main thread; only fired while a listener is registered.
 *
 * @since 1.8.0
 */
public final class SettingChangeEvent extends ZentrixEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final String path;
    private final Object previousValue;
    private final Object newValue;
    private final boolean applied;
    private final boolean formerPath;

    public SettingChangeEvent(@NotNull String path, @Nullable Object previousValue, @Nullable Object newValue,
                              boolean applied) {
        this(path, previousValue, newValue, applied, false);
    }

    /**
     * @param formerPath whether {@code path} is the one the setting had before it was renamed
     * @since 1.17.0
     */
    public SettingChangeEvent(@NotNull String path, @Nullable Object previousValue, @Nullable Object newValue,
                              boolean applied, boolean formerPath) {
        super(false);
        this.path = Objects.requireNonNull(path, "path");
        this.previousValue = previousValue;
        this.newValue = newValue;
        this.applied = applied;
        this.formerPath = formerPath;
    }

    /** The setting's {@code settings.yml} path; the one it had before when {@link #isFormerPath()}. */
    @NotNull
    public String getPath() {
        return path;
    }

    /**
     * Whether this event repeats the one just fired for the same change, under the path the setting
     * had before it was renamed.
     *
     * @since 1.17.0
     */
    public boolean isFormerPath() {
        return formerPath;
    }

    /** The value before, when there was one. */
    @NotNull
    public Optional<Object> getPreviousValue() {
        return Optional.ofNullable(previousValue);
    }

    /** The value now stored; empty when the setting was cleared. */
    @NotNull
    public Optional<Object> getNewValue() {
        return Optional.ofNullable(newValue);
    }

    /** Whether the running server was refreshed; false when that failed and a restart applies it. */
    public boolean isApplied() {
        return applied;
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
