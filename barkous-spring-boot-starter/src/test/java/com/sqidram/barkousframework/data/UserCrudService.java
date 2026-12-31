// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import com.sqidram.barkousframework.data.model.UserEntity;
import com.sqidram.barkousframework.data.model.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserCrudService extends JpaCrudService<UserRepository, UserEntity, Long> {

    public UserCrudService(UserRepository repository, JpaSearchFactory searchFactory) {
        super(repository, searchFactory);
    }
}
