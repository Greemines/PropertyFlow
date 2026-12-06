package com.propertyflow.propertyflow.model;

import org.junit.jupiter.api.Test;

import static com.propertyflow.propertyflow.model.LeadStage.CLOSED_LOST;
import static com.propertyflow.propertyflow.model.LeadStage.CLOSED_WON;
import static com.propertyflow.propertyflow.model.LeadStage.CONTACTED;
import static com.propertyflow.propertyflow.model.LeadStage.NEGOTIATION;
import static com.propertyflow.propertyflow.model.LeadStage.NEW;
import static com.propertyflow.propertyflow.model.LeadStage.VISIT_SCHEDULED;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeadStageTest {

    @Test
    void leadMovesForwardOneStageAtATime() {
        assertTrue(NEW.canMoveTo(CONTACTED));
        assertTrue(CONTACTED.canMoveTo(VISIT_SCHEDULED));
        assertTrue(VISIT_SCHEDULED.canMoveTo(NEGOTIATION));
        assertTrue(NEGOTIATION.canMoveTo(CLOSED_WON));
    }

    @Test
    void stagesCannotBeSkipped() {
        assertFalse(NEW.canMoveTo(CLOSED_WON));
        assertFalse(NEW.canMoveTo(VISIT_SCHEDULED));
        assertFalse(CONTACTED.canMoveTo(NEGOTIATION));
    }

    @Test
    void stagesCannotMoveBackward() {
        assertFalse(CONTACTED.canMoveTo(NEW));
        assertFalse(NEGOTIATION.canMoveTo(CONTACTED));
    }

    @Test
    void closedStagesAreFinal() {
        assertTrue(CLOSED_WON.isClosed());
        assertTrue(CLOSED_LOST.isClosed());
        assertFalse(NEW.isClosed());
        assertFalse(CLOSED_WON.canMoveTo(NEW));
        assertFalse(CLOSED_LOST.canMoveTo(CONTACTED));
    }
}