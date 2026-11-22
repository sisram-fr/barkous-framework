package com.sqidram.barkousframework.archunit.badmodules.billing;

import com.sqidram.barkousframework.archunit.badmodules.shop.domain.repository.CartRepository;

/** Uses a repository of shop: not allowed. */
public class Billing {
    public void bill(CartRepository carts) {
        carts.save("1");
    }
}
