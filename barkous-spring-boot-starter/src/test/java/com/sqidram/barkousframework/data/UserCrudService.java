package com.sqidram.barkousframework.data;

import com.sqidram.barkousframework.data.model.UserEntity;
import com.sqidram.barkousframework.data.model.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserCrudService extends JpaCrudService<UserRepository, UserEntity, Long> {

    public UserCrudService(UserRepository repository, EntitySearchSupport entitySearchSupport) {
        super(repository, entitySearchSupport);
    }
}
