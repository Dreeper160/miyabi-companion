package com.miyabi.companion.profile;

import net.minecraftforge.common.capabilities.AutoRegisterCapability;

import java.util.Optional;
import java.util.UUID;

/**
 * M-02 — Capability d'attachement d'une maid à un profil (DEC-36).
 *
 * <p>Cette interface ne connaît aucun type TLM. Elle est attachée aux entités maid par
 * {@code bootstrap} (M-00), seul paquet qui importe TLM.
 */
@AutoRegisterCapability
public interface MiyabiProfile {

    /** Identifiant du profil rattaché, ou vide si aucun profil n'est encore connu. */
    Optional<UUID> profileId();
}
