/**
 * The student model and its rules, in plain Java. Other modules may use {@code aggregate}, {@code
 * valueobject} and {@code event} (named interfaces), never {@code repository}, {@code service} or
 * {@code student.internal}.
 */
@DomainRing
@NullMarked
package com.sqidram.example.student.domain;

import org.jmolecules.architecture.onion.simplified.DomainRing;
import org.jspecify.annotations.NullMarked;
