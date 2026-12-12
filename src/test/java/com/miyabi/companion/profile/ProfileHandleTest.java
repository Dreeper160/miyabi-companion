package com.miyabi.companion.profile;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tranche 2.2 : porteur de capability. */
class ProfileHandleTest {

    private final UUID id = UUID.fromString("33333333-3333-3333-3333-333333333333");

    @Test
    void startsEmpty() {
        assertTrue(new ProfileHandle().profileId().isEmpty());
    }

    @Test
    void attachThenDetach() {
        ProfileHandle handle = new ProfileHandle();
        handle.attach(id);
        assertEquals(id, handle.profileId().orElseThrow());

        handle.detach();
        assertTrue(handle.profileId().isEmpty());
    }

    @Test
    void rejectsNullAttach() {
        assertThrows(NullPointerException.class, () -> new ProfileHandle().attach(null));
    }

    @Test
    void keepsConstructorId() {
        assertEquals(id, new ProfileHandle(id).profileId().orElseThrow());
    }
}
