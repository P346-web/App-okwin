package com.example

import com.example.data.FirestoreRestClient
import com.example.data.TournamentRepository
import com.example.model.UserProfile
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun vipAndIndividualItemOwnershipRespectExpiry() {
    val futureIso = FirestoreRestClient.formatIsoUtc(System.currentTimeMillis() + 86_400_000L)
    val pastIso = FirestoreRestClient.formatIsoUtc(System.currentTimeMillis() - 86_400_000L)

    assertTrue(TournamentRepository.isVipActive(UserProfile(vipExpiryIso = futureIso)))
    assertFalse(TournamentRepository.isVipActive(UserProfile(vipExpiryIso = pastIso)))

    val itemUser =
      UserProfile(
        purchasedItems = listOf("gold_crown", "blue_tick"),
        purchasedItemExpiries = mapOf("gold_crown" to futureIso, "blue_tick" to pastIso),
      )
    assertTrue(TournamentRepository.ownsItem(itemUser, "gold_crown"))
    assertFalse(TournamentRepository.ownsItem(itemUser, "blue_tick"))
    assertFalse(TournamentRepository.ownsItem(itemUser, "avatar_upload"))
  }

  @Test
  fun timestampParsingHandlesIsoAndSeconds() {
    val ms = TournamentRepository.parseMillis("2026-12-08T08:00:00.000Z")
    assertTrue(ms > 0L)
    assertEquals(1700000000000L, TournamentRepository.parseMillis(1700000000L))
  }
}
