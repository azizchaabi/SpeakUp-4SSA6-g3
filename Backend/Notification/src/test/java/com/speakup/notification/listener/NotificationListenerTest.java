package com.speakup.notification.listener;

import com.speakup.notification.dto.LearningContentEvent;
import com.speakup.notification.dto.SpeechAnalysisEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationListenerTest {

    @Test
    void listenersStoreLearningContentAndSpeechEvents() {
        NotificationListener listener = new NotificationListener();

        LearningContentEvent learningEvent = new LearningContentEvent(
                "evt-1", "COURSE_PUBLISHED", "course-01", "COURSE",
                "Oral B2", "Desc", "FR", "B2", "trainer-01",
                "Nouveau cours publié (FR - B2) : Oral B2", "2026-12-21T20:00:00Z"
        );
        SpeechAnalysisEvent speechEvent = new SpeechAnalysisEvent(
                "SPEECH_ANALYSIS_COMPLETED", "user-1", "sess-1", "rec-1",
                "Analyse terminée", "COMPLETED", "fr", 87.5, 88.0, 89.0, 85.0, "Très bien", "2026-12-21T20:01:00Z"
        );

        listener.handleLearningContentPublished(learningEvent);
        listener.handleSpeechAnalysisCompleted(speechEvent);

        assertEquals(2, listener.getNotifications().size());
        assertEquals("LEARNING-CONTENT", listener.getNotifications().get(0).get("source"));
        assertEquals("COURSE_PUBLISHED", listener.getNotifications().get(0).get("eventType"));
        assertEquals("AI-SPEECH-ANALYSIS", listener.getNotifications().get(1).get("source"));
    }
}
