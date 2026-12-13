package com.miyabi.companion.mind;

/**
 * M-05 — Trace d'une décision (DEC-69).
 *
 * <p>Intentions, score et raison lisible. La commande {@code /miyabi mind} l'affiche.</p>
 */
public record Decision(Intent intent, double score, String reason) {
}
