package lat.soulware.poi.planning.domain.model.exceptions;

import lat.soulware.poi.shared.domain.model.exceptions.BusinessRuleViolationException;

/** Thrown when a person is named without their staff identity. */
public final class MissingPersonIdException extends BusinessRuleViolationException {

    public MissingPersonIdException() {
        super();
    }
}
