package com.propertyflow.propertyflow.exception;

import com.propertyflow.propertyflow.model.LeadStage;

import java.util.stream.Collectors;

public class InvalidLeadStageException extends RuntimeException {

    public InvalidLeadStageException(LeadStage from, LeadStage to) {
        super(buildMessage(from, to));
    }

    private static String buildMessage(LeadStage from, LeadStage to) {
        if (from.isClosed()) {
            return "This lead is already " + from.getLabel() + " and cannot be changed.";
        }
        String allowed = from.allowedNext().stream()
                .map(LeadStage::getLabel)
                .collect(Collectors.joining(" or "));
        return "A lead cannot move from " + from.getLabel() + " to " + to.getLabel()
                + ". Next allowed stage: " + allowed + ".";
    }
}