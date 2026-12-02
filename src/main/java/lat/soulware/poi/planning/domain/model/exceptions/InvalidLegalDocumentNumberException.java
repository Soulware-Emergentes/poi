package lat.soulware.poi.planning.domain.model.exceptions;

import lat.soulware.poi.planning.domain.model.valueobjects.LegalDocumentType;
import lat.soulware.poi.shared.domain.model.exceptions.BusinessRuleViolationException;

/** Thrown when a legal document's number does not have the shape its type requires. */
public final class InvalidLegalDocumentNumberException extends BusinessRuleViolationException {

    public InvalidLegalDocumentNumberException(LegalDocumentType type, String number) {
        super(type, number);
    }
}
