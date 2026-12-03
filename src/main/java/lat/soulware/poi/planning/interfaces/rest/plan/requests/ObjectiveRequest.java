package lat.soulware.poi.planning.interfaces.rest.plan.requests;

import java.util.List;

/**
 * An objective of a plan to register.
 *
 * @param name        what the objective is called
 * @param description what the objective is
 * @param activities  its activities, in the order they are numbered
 */
public record ObjectiveRequest(String name, String description, List<ActivityRequest> activities) {
}
