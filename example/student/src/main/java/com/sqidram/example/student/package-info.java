/**
 * Students: the core domain of the example. It shows the full Barkous style: a rich aggregate,
 * commands and queries, domain events, and a JPA adapter kept apart from the domain.
 */
@BoundedContext(name = "Students")
package com.sqidram.example.student;

import org.jmolecules.ddd.annotation.BoundedContext;
