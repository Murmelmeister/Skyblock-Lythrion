package de.murmelmeister.skyblock.islands;

import java.util.Objects;
import java.util.UUID;

public record Island(
        UUID id,
        int ownerId,
        byte profile_slot
) {
    public Island {
        Objects.requireNonNull(id, "id must not be null");
    }
}
