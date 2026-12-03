package lat.soulware.poi.planning.application.commands.plan.intent;

import java.util.List;

import lat.soulware.poi.planning.domain.model.valueobjects.Description;
import lat.soulware.poi.planning.domain.model.valueobjects.Name;
import lat.soulware.poi.planning.domain.model.valueobjects.ObjectiveOutline;
import lat.soulware.poi.planning.domain.model.valueobjects.PlanCode;
import lat.soulware.poi.shared.application.commands.intent.CommandIntent;

/**
 * Register an operational plan as it was approved, whole.
 *
 * @param code        the years it spans, which no other plan may carry
 * @param name        what the plan is called
 * @param description what the plan is
 * @param objectives  its objectives with their activities, in the order they are numbered
 */
public record RegisterPlan(
    PlanCode code,
    Name name,
    Description description,
    List<ObjectiveOutline> objectives
) implements CommandIntent {

    public RegisterPlan {
        objectives = objectives == null ? List.of() : List.copyOf(objectives);
    }
}
