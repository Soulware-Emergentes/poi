package lat.soulware.poi.planning.domain.model.exceptions;

import lat.soulware.poi.shared.domain.model.exceptions.BusinessRuleViolationException;

/** Thrown when an objective is registered with no activity. */
public final class ObjectiveWithoutActivitiesException extends BusinessRuleViolationException {

    public ObjectiveWithoutActivitiesException() {
        super();
    }
}
