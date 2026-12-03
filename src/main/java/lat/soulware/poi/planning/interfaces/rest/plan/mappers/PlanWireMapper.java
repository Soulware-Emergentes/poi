package lat.soulware.poi.planning.interfaces.rest.plan.mappers;

import java.util.List;
import java.util.UUID;

import lat.soulware.poi.planning.application.commands.plan.intent.RegisterPlan;
import lat.soulware.poi.planning.application.queries.plans.criteria.AllPlans;
import lat.soulware.poi.planning.application.queries.plans.criteria.PlanById;
import lat.soulware.poi.planning.application.queries.plans.results.ActivityResult;
import lat.soulware.poi.planning.application.queries.plans.results.ObjectiveResult;
import lat.soulware.poi.planning.application.queries.plans.results.PlanResult;
import lat.soulware.poi.planning.application.queries.plans.results.PlansResult;
import lat.soulware.poi.planning.domain.model.valueobjects.ActivityId;
import lat.soulware.poi.planning.domain.model.valueobjects.ActivityOutline;
import lat.soulware.poi.planning.domain.model.valueobjects.Description;
import lat.soulware.poi.planning.domain.model.valueobjects.MeasurementUnit;
import lat.soulware.poi.planning.domain.model.valueobjects.Name;
import lat.soulware.poi.planning.domain.model.valueobjects.ObjectiveId;
import lat.soulware.poi.planning.domain.model.valueobjects.ObjectiveOutline;
import lat.soulware.poi.planning.domain.model.valueobjects.PlanCode;
import lat.soulware.poi.planning.domain.model.valueobjects.PlanId;
import lat.soulware.poi.planning.domain.model.valueobjects.Target;
import lat.soulware.poi.planning.interfaces.rest.plan.requests.ActivityRequest;
import lat.soulware.poi.planning.interfaces.rest.plan.requests.ObjectiveRequest;
import lat.soulware.poi.planning.interfaces.rest.plan.requests.RegisterPlanRequest;
import lat.soulware.poi.planning.interfaces.rest.plan.responses.PlansResponse;
import lat.soulware.poi.planning.interfaces.rest.plan.responses.ActivityResponse;
import lat.soulware.poi.planning.interfaces.rest.plan.responses.ObjectiveResponse;
import lat.soulware.poi.planning.interfaces.rest.plan.responses.PlanResponse;
import lat.soulware.poi.shared.interfaces.rest.mappers.WireMapper;
import lat.soulware.poi.shared.interfaces.rest.security.Caller;
import lat.soulware.poi.shared.interfaces.rest.security.Role;

/** Converts what {@code PlanController} receives and answers. */
public final class PlanWireMapper implements WireMapper {

    private PlanWireMapper() {
    }

    /**
     * Only a planner registers a plan, so the caller must act as one. Each objective and activity is
     * given its identity here, since the plan that stores them answers only with its own.
     */
    public static RegisterPlan toRegisterPlan(RegisterPlanRequest request, Caller caller) {
        caller.actingAs(Role.PLANNER);
        List<ObjectiveOutline> objectives = request.objectives() == null
            ? List.of()
            : request.objectives().stream()
                .map(PlanWireMapper::toObjectiveOutline)
                .toList();

        return new RegisterPlan(
            PlanCode.parse(request.code()),
            new Name(request.name()),
            new Description(request.description()),
            objectives
        );
    }

    private static ObjectiveOutline toObjectiveOutline(ObjectiveRequest request) {
        List<ActivityOutline> activities = request.activities() == null
            ? List.of()
            : request.activities().stream()
                .map(PlanWireMapper::toActivityOutline)
                .toList();

        return new ObjectiveOutline(
            new ObjectiveId(UUID.randomUUID()),
            new Name(request.name()),
            new Description(request.description()),
            activities
        );
    }

    private static ActivityOutline toActivityOutline(ActivityRequest request) {
        return new ActivityOutline(
            new ActivityId(UUID.randomUUID()),
            new Name(request.name()),
            new Description(request.description()),
            new MeasurementUnit(request.measurementUnit()),
            new Target(request.target())
        );
    }

    public static PlanById toPlanById(PlanId planId) {
        return new PlanById(planId.value());
    }

    public static AllPlans toAllPlans() {
        return new AllPlans();
    }

    public static PlansResponse toPlansResponse(PlansResult result) {
        return new PlansResponse(result.plans().stream()
            .map(PlanWireMapper::toPlanResponse)
            .toList()
        );
    }

    public static PlanResponse toPlanResponse(PlanResult plan) {
        return new PlanResponse(
            plan.id(),
            plan.code(),
            plan.name(),
            plan.description(),
            plan.completed(),
            plan.objectives().stream()
                .map(PlanWireMapper::toObjectiveResponse)
                .toList()
        );
    }

    public static ObjectiveResponse toObjectiveResponse(ObjectiveResult objective) {
        return new ObjectiveResponse(
            objective.id(),
            objective.code(),
            objective.name(),
            objective.description(),
            objective.completed(),
            objective.activities().stream()
                .map(PlanWireMapper::toActivityResponse)
                .toList()
        );
    }

    public static ActivityResponse toActivityResponse(ActivityResult activity) {
        return new ActivityResponse(
            activity.id(),
            activity.code(),
            activity.name(),
            activity.description(),
            activity.measurementUnit(),
            activity.target(),
            activity.completed()
        );
    }
}
