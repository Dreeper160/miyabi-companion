package com.miyabi.companion.persist;

import com.miyabi.companion.profile.CompanionProfile;
import com.miyabi.companion.profile.ProfileSchema;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tranche 2.2 : aller-retour NBT, refus propre des entrées illisibles. */
class ProfileCodecTest {

    private final UUID owner = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID host = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Test
    void roundTripKeepsAllFields() {
        CompanionProfile profile = CompanionProfile.create(owner, host, "Yukari");
        CompoundTag tag = ProfileCodec.write(profile);

        Optional<CompanionProfile> read = ProfileCodec.read(tag);

        assertTrue(read.isPresent());
        assertEquals(profile, read.get());
        assertEquals(profile.profileId(), ProfileCodec.idOf(tag).orElseThrow());
        assertEquals(ProfileSchema.CURRENT, ProfileCodec.versionOf(tag));
    }

    @Test
    void roundTripKeepsDetachedProfile() {
        CompanionProfile profile = CompanionProfile.create(owner, "Reimu");
        CompoundTag tag = ProfileCodec.write(profile);

        CompanionProfile read = ProfileCodec.read(tag).orElseThrow();

        assertFalse(read.isAttached());
        assertEquals(profile, read);
    }

    @Test
    void unknownVersionIsNotRead() {
        CompoundTag tag = ProfileCodec.write(CompanionProfile.create(owner, "A"));
        tag.putInt(ProfileCodec.SCHEMA_VERSION, ProfileSchema.CURRENT + 1);

        assertTrue(ProfileCodec.read(tag).isEmpty());
        assertEquals(ProfileSchema.CURRENT + 1, ProfileCodec.versionOf(tag));
    }

    @Test
    void missingFieldsAreNotRead() {
        assertTrue(ProfileCodec.read(new CompoundTag()).isEmpty());
        assertEquals(0, ProfileCodec.versionOf(new CompoundTag()));
        assertTrue(ProfileCodec.idOf(new CompoundTag()).isEmpty());
    }

    @Test
    void invalidNameIsNotRead() {
        CompoundTag tag = ProfileCodec.write(CompanionProfile.create(owner, "A"));
        tag.putString(ProfileCodec.NAME, "   ");

        assertTrue(ProfileCodec.read(tag).isEmpty());
    }
}
