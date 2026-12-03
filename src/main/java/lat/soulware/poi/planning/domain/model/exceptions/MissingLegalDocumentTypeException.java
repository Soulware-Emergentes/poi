package lat.soulware.poi.planning.domain.model.exceptions;

import lat.soulware.poi.shared.domain.model.exceptions.BusinessRuleViolationException;

/** Thrown when a legal document names no type. */
public final class MissingLegalDocumentTypeException extends BusinessRuleViolationException {

    public MissingLegalDocumentTypeException() {
        super();
    }
}
