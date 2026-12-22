package dev.itsharshxd.zentrix.api.challenge;

import dev.itsharshxd.zentrix.api.addon.Registration;
import org.jetbrains.annotations.NotNull;

/**
 * An addon's challenge, registered with {@link ChallengeService#register}. It is listed with the
 * server's own challenges until it is unregistered or its owner disables; players' progress on it
 * is stored under its ID and counts again when it is registered again.
 *
 * @since 1.17.0
 */
public interface ChallengeRegistration extends Registration {

    /** The challenge as currently in force. */
    @NotNull
    ChallengeDefinition definition();

    /**
     * Replaces the challenge with a changed copy, keeping everyone's stored progress. In matches
     * under way, progress towards it as a match challenge starts again under the new objective.
     *
     * @param updated the new definition; must keep the same ID
     * @throws IllegalArgumentException when the ID differs or the definition does not validate
     * @throws IllegalStateException    when the registration has ended
     */
    void update(@NotNull ChallengeDefinition updated);
}
