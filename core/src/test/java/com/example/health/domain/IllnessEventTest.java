package com.example.health.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class IllnessEventTest {

    @Test
    void testIllnessEventCreation() {
        LocalDateTime now = LocalDateTime.now();
        IllnessEvent event = new IllnessEvent(IllnessType.MIGRAINE, now);

        // Test basic properties
        assertNotNull(event.getId());
        assertEquals(IllnessType.MIGRAINE, event.getType());
        assertEquals(now, event.getStartTime());
        assertTrue(event.getSymptoms().isEmpty());
        assertTrue(event.getTriggers().isEmpty());

        // Test adding symptom
        Symptom symptom = new Symptom("Nausea", "Feeling sick", 5);
        event.addSymptom(symptom);
        assertEquals(1, event.getSymptoms().size());
        assertEquals("Nausea", event.getSymptoms().get(0).getName());

        // Test adding trigger
        Trigger trigger = new Trigger("Chocolate", "Diet");
        event.addTrigger(trigger);
        assertEquals(1, event.getTriggers().size());
        assertEquals("Diet", event.getTriggers().get(0).getCategory());

        // Test severity
        event.setSeverity(8);
        assertEquals(8, event.getSeverity());
    }
}
