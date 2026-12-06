package com.hostelease.nlp;

import com.hostelease.enums.ComplaintStatus;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NlpServiceTest {
    private final NlpService nlp = new NlpService();

    @Test void electricityOutageIsHighUrgencyElectricity() {
        var a = nlp.analyze("The electricity in my room has been disconnected since last night.");
        assertEquals("Electricity", a.category());
        assertEquals("HIGH", a.urgency());
        assertTrue(a.sentimentScore() < 50);
    }
    @Test void sparksAreCritical() {
        var a = nlp.analyze("There are sparks from the socket and exposed wire near my bed");
        assertEquals("CRITICAL", a.urgency());
        assertTrue(a.hazardDetected());
    }
    @Test void negativeSentimentAloneIsNotUrgent() {
        var a = nlp.analyze("I am very frustrated and angry, this is terrible.");
        assertTrue(a.sentimentScore() < 40);
        assertEquals("LOW", a.urgency());
    }
    @Test void positiveFeedback() {
        var a = nlp.analyze("Thank you, the wifi is working great and the staff was helpful");
        assertTrue(a.sentimentScore() >= 60);
        assertEquals("Wi-Fi and internet", a.category());
    }
    @Test void negationFlipsSign() {
        assertTrue(nlp.analyze("the food is not good").sentimentScore() < 50);
    }
    @Test void neutralHasScore50() {
        var a = nlp.analyze("Please check the room");
        assertEquals(50, a.sentimentScore());
        assertEquals("Neutral", a.sentimentLabel());
    }
    @Test void scaleBoundaries() {
        assertEquals("Very Negative", NlpService.labelFor(19));
        assertEquals("Negative", NlpService.labelFor(20));
        assertEquals("Neutral", NlpService.labelFor(40));
        assertEquals("Positive", NlpService.labelFor(60));
        assertEquals("Very Positive", NlpService.labelFor(80));
    }
    @Test void marathiSparksAreCritical() {
        var a = nlp.analyze("माझ्या खोलीत वायरमधून ठिणग्या येत आहेत, खूप धोकादायक");
        assertEquals("mr", a.language());
        assertEquals("Electricity", a.category());
        assertEquals("CRITICAL", a.urgency());
        assertTrue(a.sentimentScore() < 40);
    }
    @Test void marathiNoWaterIsHigh() {
        var a = nlp.analyze("आमच्या खोलीत सकाळपासून पाणी नाही");
        assertEquals("Water supply", a.category());
        assertEquals("HIGH", a.urgency());
    }
    @Test void hindiNoElectricityIsHigh() {
        var a = nlp.analyze("मेरे कमरे में बिजली नहीं है कल रात से");
        assertEquals("hi", a.language());
        assertEquals("Electricity", a.category());
        assertEquals("HIGH", a.urgency());
    }
    @Test void hindiPostpositionNegationFlipsSentiment() {
        assertTrue(nlp.analyze("खाना अच्छा नहीं है").sentimentScore() < 40);
        assertTrue(nlp.analyze("सफाई अच्छी है, धन्यवाद").sentimentScore() >= 60);
    }
    @Test void marathiPositiveFeedback() {
        var a = nlp.analyze("धन्यवाद, वाईफाय आता खूप चांगले आहे");
        assertEquals("Wi-Fi and internet", a.category());
        assertTrue(a.sentimentScore() >= 60);
    }
    @Test void romanizedHindiAndMarathiDetected() {
        assertEquals("HIGH", nlp.analyze("paani nahi aahe kal se").urgency());
        assertEquals("mr-Latn", nlp.analyze("paani nahi aahe kal se").language());
        assertEquals("hi-Latn", nlp.analyze("bijli nahi hai, bahut pareshan hu").language());
    }
    @Test void negativeToneInHindiAloneIsNotUrgent() {
        assertEquals("LOW", nlp.analyze("मैं बहुत परेशान और गुस्सा हूँ").urgency());
    }
    @Test void statusTransitions() {
        assertTrue(ComplaintStatus.SUBMITTED.canMoveTo(ComplaintStatus.ACKNOWLEDGED));
        assertFalse(ComplaintStatus.SUBMITTED.canMoveTo(ComplaintStatus.RESOLVED));
        assertTrue(ComplaintStatus.RESOLVED.canMoveTo(ComplaintStatus.REOPENED));
        assertFalse(ComplaintStatus.RESOLVED.canMoveTo(ComplaintStatus.IN_PROGRESS));
    }

    @Test void angryEmojiAloneMakesComplaintNegative() {
        var a = nlp.analyze("The fan in my room stopped yesterday \uD83D\uDE21");
        assertTrue(a.sentimentScore() < 40, "score was " + a.sentimentScore());
        assertTrue(a.signals().stream().anyMatch(x -> x.startsWith("emoji")));
    }
    @Test void happyEmojiAloneMakesComplaintPositive() {
        var a = nlp.analyze("The room was repainted today \uD83D\uDE04");
        assertTrue(a.sentimentScore() >= 60, "score was " + a.sentimentScore());
    }
    @Test void repeatedEmojiStrengthensSentiment() {
        int one = nlp.analyze("Water pressure is low \uD83D\uDE1F").sentimentScore();
        int three = nlp.analyze("Water pressure is low \uD83D\uDE1F\uD83D\uDE1F\uD83D\uDE1F").sentimentScore();
        assertTrue(three < one);
    }
    @Test void textWithoutEmojiIsUnchanged() {
        assertEquals(50, nlp.analyze("The room number is 204").sentimentScore());
    }
}
