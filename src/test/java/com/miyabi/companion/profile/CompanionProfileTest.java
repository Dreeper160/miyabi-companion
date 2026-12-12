package com.miyabi.companion.profile;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tranche 2.1 : identité, immuabilité et version du profil. */
class CompanionProfileTest {

    private final UUID owner = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID host = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Test
    void createsDetachedProfile() {
        CompanionProfile profile = CompanionProfile.create(owner, "Yukari");

        assertNotNull(profile.profileId());
        assertEquals(ProfileSchema.CURRENT, profile.schemaVersion());
        assertEquals(owner, profile.ownerId());
        assertNull(profile.hostId());
        assertFalse(profile.isAttached());
        assertTrue(profile.isReadable());
    }

    @Test
    void createsAttachedProfile() {
        CompanionProfile profile = CompanionProfile.create(owner, host, "Yukari");

        assertEquals(host, profile.hostId());
        assertTrue(profile.isAttached());
        assertTrue(profile.isReadable());
    }

    @Test
    void givesEachProfileItsOwnId() {
        CompanionProfile first = CompanionProfile.create(owner, "A");
        CompanionProfile second = CompanionProfile.create(owner, "B");

        assertNotEquals(first.profileId(), second.profileId());
    }

    @Test
    void attachAndDetachKeepIdentity() {
        CompanionProfile profile = CompanionProfile.create(owner, "Yukari");

        CompanionProfile attached = profile.withHost(host);
        assertEquals(profile.profileId(), attached.profileId());
        assertEquals(owner, attached.ownerId());
        assertEquals("Yukari", attached.name());
        assertEquals(host, attached.hostId());
        assertTrue(attached.isAttached());

        CompanionProfile detached = attached.withHost(null);
        assertNull(detached.hostId());
        assertEquals(profile.profileId(), detached.profileId());
        assertEquals(owner, detached.ownerId());
    }

    @Test
    void trimsName() {
        assertEquals("Reimu", CompanionProfile.create(owner, "  Reimu  ").name());
    }

    @Test
    void rejectsBlankOrTooLongName() {
        assertThrows(IllegalArgumentException.class, () -> CompanionProfile.create(owner, "   "));
        assertThrows(IllegalArgumentException.class,
                () -> CompanionProfile.create(owner, "x".repeat(CompanionProfile.NAME_MAX + 1)));
        assertEquals(CompanionProfile.NAME_MAX,
                CompanionProfile.create(owner, "x".repeat(CompanionProfile.NAME_MAX)).name().length());
    }

    @Test
    void rejectsNullIds() {
        assertThrows(NullPointerException.class, () -> CompanionProfile.create(null, "A"));
        assertThrows(NullPointerException.class,
                () -> new CompanionProfile(null, ProfileSchema.CURRENT, owner, null, "A"));
        assertThrows(NullPointerException.class,
                () -> new CompanionProfile(UUID.randomUUID(), ProfileSchema.CURRENT, null, null, "A"));
    }

    @Test
    void rejectsZeroVersionAndFlagsFutureVersion() {
        assertThrows(IllegalArgumentException.class,
                () -> new CompanionProfile(UUID.randomUUID(), 0, owner, null, "A"));

        CompanionProfile future =
                new CompanionProfile(UUID.randomUUID(), ProfileSchema.CURRENT + 1, owner, null, "A");
        assertFalse(future.isReadable());
        assertTrue(ProfileSchema.isSupported(ProfileSchema.CURRENT));
        assertFalse(ProfileSchema.isSupported(ProfileSchema.CURRENT + 1));
    }

    @Test
    void equalContentMeansEqualProfile() {
        UUID id = UUID.randomUUID();
        CompanionProfile a = new CompanionProfile(id, ProfileSchema.CURRENT, owner, null, "A");
        CompanionProfile b = new CompanionProfile(id, ProfileSchema.CURRENT, owner, null, "A");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
