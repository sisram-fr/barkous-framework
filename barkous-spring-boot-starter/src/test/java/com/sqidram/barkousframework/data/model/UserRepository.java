package com.sqidram.barkousframework.data.model;

import com.sqidram.barkousframework.data.BarkousRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends BarkousRepository<UserEntity, Long> {}
