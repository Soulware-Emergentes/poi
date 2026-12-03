package lat.soulware.poi.planning.domain.model.exceptions;

import lat.soulware.poi.shared.domain.model.exceptions.BusinessRuleViolationException;

/** Thrown when a plan is registered with no objective. */
public final class PlanWithoutObjectivesException extends BusinessRuleViolationException {

    public PlanWithoutObjectivesException() {
        super();
    }
}
