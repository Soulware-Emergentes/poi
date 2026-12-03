package lat.soulware.poi.planning.interfaces.rest.plan.requests;

import java.util.List;

/**
 * An approved plan to register, whole.
 *
 * @param code        the years the plan spans, such as {@code 2025-2030}
 * @param name        what the plan is called
 * @param description what the plan is
 * @param objectives  its objectives, in the order they are numbered
 */
public record RegisterPlanRequest(
    String code,
    String name,
    String description,
    List<ObjectiveRequest> objectives
) {
}
