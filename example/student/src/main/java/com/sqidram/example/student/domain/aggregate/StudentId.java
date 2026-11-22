package com.sqidram.example.student.domain.aggregate;

import com.sqidram.barkousframework.kernel.ddd.TypedId;
import java.util.UUID;

/** The identifier of a student. A typed identifier cannot be mixed up with another one. */
public record StudentId(UUID value) implements TypedId<UUID> {

    public static StudentId generate() {
        return new StudentId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
