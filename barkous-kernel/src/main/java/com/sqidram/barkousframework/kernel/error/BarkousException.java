// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.error;

import java.util.List;

/**
 * An exception that carries error messages for the client. The web feature turns it into an {@link
 * ErrorPayload}.
 */
public interface BarkousException {
    List<ErrorMessage> getErrorMessages();
}
