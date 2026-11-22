package com.sqidram.barkousframework.kernel.error;

import java.util.List;

/**
 * An exception that carries error messages for the client. The web feature turns it into an {@link
 * ErrorPayload}.
 */
public interface BarkousException {
    List<ErrorMessage> getErrorMessages();
}
