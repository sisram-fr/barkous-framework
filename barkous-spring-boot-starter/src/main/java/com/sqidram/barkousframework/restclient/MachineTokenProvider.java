// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.restclient;

import java.util.Optional;

/**
 * Supplies the access token of the application itself (machine-to-machine), used by the Feign
 * clients when no user token is available, for instance in a batch.
 */
@FunctionalInterface
public interface MachineTokenProvider {

    /**
     * @return the access token, or empty when none can be obtained
     */
    Optional<String> getToken();
}
