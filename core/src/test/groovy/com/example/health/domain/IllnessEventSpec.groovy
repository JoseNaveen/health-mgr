package com.example.health.domain

import spock.lang.Specification
import java.time.LocalDateTime

class IllnessEventSpec extends Specification {

    def "should create an illness event"() {
        given: "details for a new event"
        def type = IllnessType.MIGRAINE
        def startTime = LocalDateTime.now()

        when: "the event is created"
        def event = new IllnessEvent(type, startTime)

        then: "it has the correct properties"
        event.type == IllnessType.MIGRAINE
        event.startTime == startTime
        event.symptoms.empty
    }
}
