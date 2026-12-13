package com.miyabi.companion.persist;

import com.miyabi.companion.mind.MindState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MiyabiMindsDataTest {

    private final UUID profile = UUID.fromString("ed5f28a3-6287-4e75-9870-2663f492d42a");

    @Test
    void saveThenLoadKeepsNeeds() {
        MiyabiMindsData data = new MiyabiMindsData();
        MindState state = new MindState(12.5, 44.0, 55.25, 66.0, 77.75);
        data.merge(Map.of(profile, state));

        MiyabiMindsData reloaded = MiyabiMindsData.load(data.save(new CompoundTag()));

        assertEquals(1, reloaded.size());
        assertEquals(state, reloaded.byId(profile).orElseThrow());
    }

    @Test
    void corruptEntryIsSkipped() {
        CompoundTag root = new CompoundTag();
        ListTag list = new ListTag();
        list.add(new CompoundTag());
        root.put(MiyabiMindsData.MINDS, list);

        MiyabiMindsData data = MiyabiMindsData.load(root);

        assertTrue(data.all().isEmpty());
    }

    @Test
    void mergeKeepsUnloadedProfiles() {
        MiyabiMindsData data = new MiyabiMindsData();
        MindState saved = new MindState(1, 2, 3, 4, 5);
        data.merge(Map.of(profile, saved));
        UUID other = UUID.randomUUID();
        MindState otherState = new MindState(9, 9, 9, 9, 9);

        data.merge(Map.of(other, otherState));

        assertEquals(2, data.size());
        assertEquals(saved, data.byId(profile).orElseThrow());
        assertEquals(otherState, data.byId(other).orElseThrow());
    }

    @Test
    void mergeUpdatesOneProfileWithoutTouchingOthers() {
        MiyabiMindsData data = new MiyabiMindsData();
        MindState before = new MindState(50, 50, 50, 50, 50);
        data.merge(Map.of(profile, before));

        data.merge(Map.of(profile, new MindState(10, 20, 30, 40, 50)));

        assertEquals(1, data.size());
        assertEquals(10.0, data.byId(profile).orElseThrow().energy(), 0.0001);
    }

    @Test
    void anEmptySnapshotWritesNothing() {
        MiyabiMindsData data = new MiyabiMindsData();
        MindState saved = new MindState(12, 34, 56, 78, 90);
        data.merge(Map.of(profile, saved));

        data.merge(Map.of());

        assertEquals(1, data.size());
        assertEquals(saved, data.byId(profile).orElseThrow());
    }
}
