// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
/**
 * Students: the core domain of the example. It shows the full Barkous style: a rich aggregate,
 * commands and queries, domain events, and a JPA adapter kept apart from the domain.
 */
@BoundedContext(name = "Students")
package com.sqidram.example.student;

import org.jmolecules.ddd.annotation.BoundedContext;
