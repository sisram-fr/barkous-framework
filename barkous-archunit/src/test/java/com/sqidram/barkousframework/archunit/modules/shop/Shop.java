package com.sqidram.barkousframework.archunit.modules.shop;

import com.sqidram.barkousframework.archunit.modules.shop.domain.aggregate.CartId;

/** The public API of the shop module. */
public interface Shop {
    CartId open();
}
