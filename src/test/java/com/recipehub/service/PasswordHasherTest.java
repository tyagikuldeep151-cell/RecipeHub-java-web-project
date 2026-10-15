package com.recipehub.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {
  @Test
  void hashesPasswordsWithIndependentSaltsAndVerifiesThem() {
    String firstHash = PasswordHasher.hash("a-strong-password");
    String secondHash = PasswordHasher.hash("a-strong-password");

    assertNotEquals(firstHash, secondHash);
    assertTrue(PasswordHasher.matches("a-strong-password", firstHash));
    assertFalse(PasswordHasher.matches("another-password", firstHash));
  }

  @Test
  void verifiesLegacyDemoPasswordsAndRejectsMalformedHashes() {
    assertTrue(PasswordHasher.matches("password", "password"));
    assertFalse(PasswordHasher.matches("wrong", "password"));
    assertFalse(PasswordHasher.matches("password", "pbkdf2$bad$salt$hash"));
  }
}
