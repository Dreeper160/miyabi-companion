package com.miyabi.companion.profile;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

/** M-02 — Jeton Forge de {@link MiyabiProfile}. */
public final class ProfileCapability {

    /**
     * Résolu au premier accès, donc après que Forge a scanné {@code @AutoRegisterCapability}.
     */
    public static final Capability<MiyabiProfile> CAPABILITY =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    private ProfileCapability() {
    }
}
