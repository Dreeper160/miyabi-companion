package com.miyabi.companion.bootstrap;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.miyabi.companion.Miyabi;
import com.miyabi.companion.profile.MiyabiProfile;
import com.miyabi.companion.profile.ProfileCapability;
import com.miyabi.companion.profile.ProfileHandle;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;

/**
 * M-00 — Attachement de {@link MiyabiProfile} aux maids TLM (DEC-36).
 *
 * <p>Seul paquet qui connaît {@link EntityMaid}. Les autres modules passent par
 * {@link #profileOf(EntityMaid)} et par {@link ProfileCapability}.
 */
@Mod.EventBusSubscriber(modid = Miyabi.MOD_ID)
public final class MaidProfileCapability {

    private static final ResourceLocation KEY = ResourceLocation.fromNamespaceAndPath(Miyabi.MOD_ID, "profile");

    private MaidProfileCapability() {
    }

    @SubscribeEvent
    public static void onAttach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityMaid) {
            event.addCapability(KEY, new Provider());
        }
    }

    /** Capability d'une maid, si elle est attachée. */
    public static Optional<MiyabiProfile> profileOf(EntityMaid maid) {
        return maid.getCapability(ProfileCapability.CAPABILITY).resolve();
    }

    /** Remplit la capability avec l'identifiant du profil. */
    public static void remember(EntityMaid maid, java.util.UUID profileId) {
        maid.getCapability(ProfileCapability.CAPABILITY).ifPresent(capability -> {
            if (capability instanceof ProfileHandle handle) {
                handle.attach(profileId);
            }
        });
    }

    /** Fournisseur de capability, sérialisé avec l'entité. */
    public static final class Provider implements ICapabilitySerializable<CompoundTag> {

        private static final String PROFILE_ID = "profileId";

        private final ProfileHandle handle = new ProfileHandle();
        private final LazyOptional<MiyabiProfile> optional = LazyOptional.of(() -> handle);

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
            return ProfileCapability.CAPABILITY.orEmpty(capability, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            handle.profileId().ifPresent(id -> tag.putUUID(PROFILE_ID, id));
            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            if (tag.hasUUID(PROFILE_ID)) {
                handle.attach(tag.getUUID(PROFILE_ID));
            } else {
                handle.detach();
            }
        }
    }
}
