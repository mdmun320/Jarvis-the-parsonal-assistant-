package com.example

import com.example.data.model.ActionType
import com.example.system.CommandEngine
import com.example.system.VoiceBiometricsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `test wake word stripping and flashlight command parsing`() {
        val result = CommandEngine.parseCommand("Gervaise, turn on the flashlight")
        assertEquals(ActionType.TOGGLE_FLASHLIGHT, result.actionType)
        assertEquals("ON", result.primaryParam)
    }

    @Test
    fun `test voice lock commands parsing`() {
        val trainCmd = CommandEngine.parseCommand("Hey Gervaise, train my voice profile")
        assertEquals(ActionType.TRAIN_VOICE_PROFILE, trainCmd.actionType)

        val testCmd = CommandEngine.parseCommand("Gervaise, test voice match")
        assertEquals(ActionType.TEST_VOICE_MATCH, testCmd.actionType)

        val lockCmd = CommandEngine.parseCommand("Gervaise, lock voice to me")
        assertEquals(ActionType.TOGGLE_VOICE_MATCH, lockCmd.actionType)
    }

    @Test
    fun `test volume and alarm commands parsing`() {
        val volCmd = CommandEngine.parseCommand("Gervaise, set volume to 75%")
        assertEquals(ActionType.SET_VOLUME, volCmd.actionType)
        assertEquals(75, volCmd.numericParam)

        val alarmCmd = CommandEngine.parseCommand("Gervaise set alarm for 6:30 AM")
        assertEquals(ActionType.SET_ALARM, alarmCmd.actionType)
        assertEquals(6, alarmCmd.numericParam)
        assertEquals("30", alarmCmd.secondaryParam)
    }

    @Test
    fun `test cosine similarity math`() {
        val vectorA = listOf(1f, 0.5f, 0.2f, 0.8f)
        val vectorB = listOf(1f, 0.5f, 0.2f, 0.8f)
        val similarity = VoiceBiometricsEngine.calculateCosineSimilarity(vectorA, vectorB)
        assertTrue(similarity > 0.99f)
    }
}
