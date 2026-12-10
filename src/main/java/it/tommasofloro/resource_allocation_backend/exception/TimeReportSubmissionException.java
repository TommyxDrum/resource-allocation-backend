package it.tommasofloro.resource_allocation_backend.exception;

import it.tommasofloro.resource_allocation_backend.dto.response.TimeReportValidationIssue;

import java.util.List;

public class TimeReportSubmissionException extends RuntimeException {

    private final List<TimeReportValidationIssue> issues;

    public TimeReportSubmissionException(
            List<TimeReportValidationIssue> issues) {

        super("Il Time Report contiene problemi che impediscono l'invio");
        this.issues = List.copyOf(issues);
    }

    public List<TimeReportValidationIssue> getIssues() {
        return issues;
    }
}