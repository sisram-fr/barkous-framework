// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.model;

import com.sqidram.barkousframework.data.BarkousRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends BarkousRepository<UserEntity, Long> {}
