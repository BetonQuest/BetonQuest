package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.instruction.Argument;

/**
 * The messages to log when a test succeeds or fails.
 *
 * @param messageOnFailure the message to log when a test fails
 * @param messageOnSuccess the message to log when a test succeeds
 */
public record TestMessages(Argument<String> messageOnFailure, Argument<String> messageOnSuccess) {

}
