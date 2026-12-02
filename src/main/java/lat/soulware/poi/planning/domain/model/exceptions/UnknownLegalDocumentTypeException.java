package lat.soulware.poi.planning.domain.model.exceptions;

import lat.soulware.poi.shared.domain.model.exceptions.BusinessRuleViolationException;

/** Thrown when a legal document type is written as no known type. */
public final class UnknownLegalDocumentTypeException extends BusinessRuleViolationException {

    public UnknownLegalDocumentTypeException(String name) {
        super(name);
    }
}
