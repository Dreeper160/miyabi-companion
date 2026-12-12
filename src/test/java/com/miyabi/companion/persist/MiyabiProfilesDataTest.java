package com.miyabi.companion.persist;

import com.miyabi.companion.profile.CompanionProfile;
import com.miyabi.companion.profile.ProfileSchema;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tranche 2.2 : enregistrement, relecture et quarantaine. */
class MiyabiProfilesDataTest {

    private final UUID owner = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID host = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Test
    void saveThenLoadKeepsProfiles() {
        MiyabiProfilesData data = new MiyabiProfilesData();
        CompanionProfile attached = CompanionProfile.create(owner, host, "Yukari");
        CompanionProfile detached = CompanionProfile.create(owner, "Reimu");
        data.store(attached);
        data.store(detached);

        MiyabiProfilesData reloaded = MiyabiProfilesData.load(data.save(new CompoundTag()));

        assertEquals(2, reloaded.all().size());
        assertEquals(attached, reloaded.byId(attached.profileId()).orElseThrow());
        assertEquals(attached, reloaded.byHost(host).orElseThrow());
        assertFalse(reloaded.byHost(detached.profileId()).isPresent());
    }

    @Test
    void storeReplacesExistingProfile() {
        MiyabiProfilesData data = new MiyabiProfilesData();
        CompanionProfile profile = CompanionProfile.create(owner, "Yukari");
        data.store(profile);
        data.store(profile.withHost(host));

        assertEquals(1, data.all().size());
        assertEquals(profile.profileId(), data.byHost(host).orElseThrow().profileId());
    }

    @Test
    void removeClearsHostLookup() {
        MiyabiProfilesData data = new MiyabiProfilesData();
        CompanionProfile profile = CompanionProfile.create(owner, host, "Yukari");
        data.store(profile);

        assertTrue(data.remove(profile.profileId()));
        assertFalse(data.remove(profile.profileId()));
        assertTrue(data.byHost(host).isEmpty());
    }

    @Test
    void unknownVersionGoesToQuarantine() {
        CompanionProfile profile = CompanionProfile.create(owner, "Yukari");
        CompoundTag entry = ProfileCodec.write(profile);
        entry.putInt(ProfileCodec.SCHEMA_VERSION, ProfileSchema.CURRENT + 1);

        CompoundTag root = new CompoundTag();
        ListTag list = new ListTag();
        list.add(entry);
        root.put(MiyabiProfilesData.PROFILES, list);

        MiyabiProfilesData data = MiyabiProfilesData.load(root);

        assertTrue(data.all().isEmpty());
        assertEquals(1, data.quarantineCount());
        assertTrue(data.quarantined(profile.profileId()).isPresent());

        MiyabiProfilesData reloaded = MiyabiProfilesData.load(data.save(new CompoundTag()));
        assertEquals(1, reloaded.quarantineCount());
        assertTrue(reloaded.all().isEmpty());
    }

    @Test
    void corruptEntryIsDroppedWithoutFailing() {
        CompoundTag root = new CompoundTag();
        ListTag list = new ListTag();
        list.add(new CompoundTag());
        root.put(MiyabiProfilesData.PROFILES, list);

        MiyabiProfilesData data = MiyabiProfilesData.load(root);

        assertTrue(data.all().isEmpty());
        assertEquals(0, data.quarantineCount());
    }
}
