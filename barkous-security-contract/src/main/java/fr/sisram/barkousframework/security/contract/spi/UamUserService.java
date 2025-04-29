package fr.sisram.barkousframework.security.contract.spi;

import fr.sisram.barkousframework.security.contract.exceptions.UserNotFoundException;
import fr.sisram.barkousframework.security.contract.model.GenericUser;

public interface UamUserService {

    GenericUser getUserByUsername(String username) throws UserNotFoundException;
}
