package com.guiaheartopia.app

import com.guiaheartopia.app.data.TutorialStart
import com.guiaheartopia.app.data.TutorialStore
import org.junit.Assert.assertEquals
import org.junit.Test

class TutorialStartTest {
    @Test
    fun freshInstallGetsTheFullTutorial() {
        assertEquals(TutorialStart.Full, TutorialStore.startFor(0))
    }

    @Test
    fun previousVersionGetsOnlyTheNewsTutorial() {
        assertEquals(TutorialStart.News, TutorialStore.startFor(1))
        assertEquals(TutorialStart.News, TutorialStore.startFor(TutorialStore.CURRENT_VERSION - 1))
    }

    @Test
    fun currentVersionShowsNothing() {
        assertEquals(TutorialStart.None, TutorialStore.startFor(TutorialStore.CURRENT_VERSION))
        assertEquals(TutorialStart.None, TutorialStore.startFor(TutorialStore.CURRENT_VERSION + 1))
    }
}
