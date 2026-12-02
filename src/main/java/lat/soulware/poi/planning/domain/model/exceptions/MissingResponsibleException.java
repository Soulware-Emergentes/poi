package lat.soulware.poi.planning.domain.model.exceptions;

import lat.soulware.poi.shared.domain.model.exceptions.BusinessRuleViolationException;

/** Thrown when a follow-up task is defined without the person responsible for it. */
public final class MissingResponsibleException extends BusinessRuleViolationException {

    public MissingResponsibleException() {
        super();
    }
}
