package com.sqidram.barkousframework.archunit.bad.application;

import com.sqidram.barkousframework.kernel.cqrs.Command;

public class MutableCommand implements Command<Void> {

    public String reference = "";
}
