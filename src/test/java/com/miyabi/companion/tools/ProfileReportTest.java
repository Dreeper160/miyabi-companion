package com.miyabi.companion.tools;

import com.miyabi.companion.profile.CompanionProfile;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tranche 2.3 : texte du diagnostic. */
class ProfileReportTest {

    private final UUID owner = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID host = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Test
    void printsIdentityAndAgreement() {
        CompanionProfile profile = CompanionProfile.create(owner, host, "Yukari");
        List<String> lines = ProfileReport.lines(
                profile, profile.profileId(), Optional.of(profile.profileId()));

        assertTrue(lines.contains("  name      : Yukari"));
        assertTrue(lines.contains("  host      : " + host));
        assertTrue(lines.contains("  mirror    : " + profile.profileId()));
        assertTrue(lines.contains("  capability: " + profile.profileId()));
        assertFalse(lines.stream().anyMatch(line -> line.contains("ALERTE")));
    }

    @Test
    void flagsMirrorMismatch() {
        CompanionProfile profile = CompanionProfile.create(owner, "A");
        List<String> lines = ProfileReport.lines(
                profile, UUID.randomUUID(), Optional.empty());

        assertTrue(lines.stream().anyMatch(line -> line.contains("ALERTE miroir")));
        assertTrue(lines.contains("  capability: vide"));
    }

    @Test
    void flagsCapabilityMismatch() {
        CompanionProfile profile = CompanionProfile.create(owner, "A");
        List<String> lines = ProfileReport.lines(
                profile, profile.profileId(), Optional.of(UUID.randomUUID()));

        assertTrue(lines.stream().anyMatch(line -> line.contains("ALERTE capability")));
    }

    @Test
    void showsNoOwnerForWildMaid() {
        CompanionProfile profile = new CompanionProfile(
                UUID.randomUUID(), 1, ProfileReport.NO_OWNER, null, "A");
        List<String> lines = ProfileReport.lines(profile, profile.profileId(), Optional.empty());

        assertTrue(lines.contains("  owner     : aucun"));
        assertTrue(lines.contains("  host      : aucun"));
    }

    @Test
    void reportsMissingProfile() {
        assertTrue(ProfileReport.missing(null).contains("  mirror    : absent"));
        UUID id = UUID.randomUUID();
        assertTrue(ProfileReport.missing(id).contains("  mirror    : " + id));
    }
}
