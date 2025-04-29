package fr.sisram.barkousframework.security.service;

import fr.sisram.barkousframework.security.contract.exceptions.UserNotFoundException;
import fr.sisram.barkousframework.security.contract.model.GenericUser;
import fr.sisram.barkousframework.security.contract.spi.UamUserService;
import java.util.Collections;

public class UserDetailServiceMock implements UamUserService {
    @Override
    public GenericUser getUserByUsername(String username) throws UserNotFoundException {

        return GenericUser.builder()
                .email("email@email.com")
                .username("testUser")
                .groups(Collections.emptyList())
                .modules(Collections.emptyList())
                .build();
    }
}
