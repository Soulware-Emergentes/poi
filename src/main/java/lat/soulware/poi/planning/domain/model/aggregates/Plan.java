package lat.soulware.poi.planning.domain.model.aggregates;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import lat.soulware.poi.planning.domain.model.entities.Activity;
import lat.soulware.poi.planning.domain.model.entities.Objective;
import lat.soulware.poi.planning.domain.model.exceptions.ActivityNotFoundException;
import lat.soulware.poi.planning.domain.model.exceptions.MissingPlanCodeException;
import lat.soulware.poi.planning.domain.model.exceptions.PlanCodeTakenException;
import lat.soulware.poi.planning.domain.model.exceptions.PlanWithoutObjectivesException;
import lat.soulware.poi.planning.domain.model.exceptions.MissingDescriptionException;
import lat.soulware.poi.planning.domain.model.exceptions.MissingNameException;
import lat.soulware.poi.planning.domain.model.valueobjects.ActivityId;
import lat.soulware.poi.planning.domain.model.valueobjects.ActivityOutline;
import lat.soulware.poi.planning.domain.model.valueobjects.ObjectiveCode;
import lat.soulware.poi.planning.domain.model.valueobjects.ObjectiveId;
import lat.soulware.poi.planning.domain.model.valueobjects.ObjectiveOutline;
import lat.soulware.poi.planning.domain.model.valueobjects.PlanCode;
import lat.soulware.poi.planning.domain.model.valueobjects.Description;
import lat.soulware.poi.planning.domain.model.valueobjects.Name;
import lat.soulware.poi.planning.domain.model.valueobjects.PlanId;
import lat.soulware.poi.planning.domain.model.valueobjects.TaskId;
import lat.soulware.poi.shared.domain.model.aggregates.AggregateRoot;
import lat.soulware.poi.shared.domain.model.aggregates.PackagedAs;

/**
 * An institutional operational plan, holding the objectives it sets out to achieve and the
 * activities each is pursued through. A plan is registered whole, as it was approved, and its
 * objectives and activities do not change afterwards. It numbers its objectives in the order they are
 * given, and each objective numbers its activities the same way, so a code is never chosen by hand.
 * No two plans carry the same code.
 *
 * <p>Tasks hang from its activities but are not part of it: there are thousands per activity, and
 * each changes on its own as deliveries arrive. The plan hears of them when they are defined and
 * when they are completed, and keeps which are still open under each activity. An activity is
 * complete once it has tasks and all are completed, an objective once it has activities and all are
 * complete, and the plan once it has objectives and all are complete. A task defined later opens
 * its activity again, and with it the objective and the plan.
 */
@PackagedAs("plan")
public class Plan extends AggregateRoot<PlanId> {
    private final PlanId id;
    private final PlanCode code;
    private final Name name;
    private final Description description;
    private final List<Objective> objectives;

    private Plan(PlanId id, PlanCode code, Name name, Description description, List<Objective> objectives) {
        if (code == null) {
            throw new MissingPlanCodeException();
        }
        if (name == null) {
            throw new MissingNameException();
        }
        if (description == null) {
            throw new MissingDescriptionException();
        }
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
        this.objectives = new ArrayList<>(objectives);
    }

    /**
     * Registers a plan as it was approved, whole: its objectives numbered in the order given, and each
     * objective's activities numbered the same way under it.
     *
     * @param id          the plan's identity
     * @param code        the plan's business identity
     * @param name        what the plan is called
     * @param description what the plan is
     * @param objectives  its objectives with their activities, in order, at least one
     * @param sameCode    the plan already carrying {@code code}, empty when there is none
     * @return the registered plan
     * @throws PlanWithoutObjectivesException if no objective is given
     * @throws PlanCodeTakenException        if another plan carries the code
     */
    public static Plan register(
        PlanId id,
        PlanCode code,
        Name name,
        Description description,
        List<ObjectiveOutline> objectives,
        Optional<Plan> sameCode
    ) {
        Plan plan = new Plan(id, code, name, description, List.of());
        if (objectives == null || objectives.isEmpty()) {
            throw new PlanWithoutObjectivesException();
        }
        if (sameCode.isPresent()) {
            throw new PlanCodeTakenException(code.value());
        }
        for (ObjectiveOutline objective : objectives) {
            Objective registered = plan.defineObjective(objective.id(), objective.name(), objective.description());
            for (ActivityOutline activity : objective.activities()) {
                registered.defineActivity(
                    activity.id(),
                    activity.name(),
                    activity.description(),
                    activity.measurementUnit(),
                    activity.target()
                );
            }
        }
        return plan;
    }

    /**
     * Rebuilds a plan already defined.
     *
     * @param id          the plan's identity
     * @param code        the plan's business identity
     * @param name        what the plan is called
     * @param description what the plan is
     * @param objectives  the objectives defined under it, with their activities
     * @return the plan as stored
     */
    public static Plan reconstitute(
        PlanId id,
        PlanCode code,
        Name name,
        Description description,
        List<Objective> objectives
    ) {
        return new Plan(id, code, name, description, objectives);
    }

    /** Defines an objective under this plan, numbered right after the last one, or 01 when it is the first. */
    private Objective defineObjective(ObjectiveId id, Name name, Description description) {
        ObjectiveCode code = this.objectives.stream()
            .map(objective -> objective.getCode())
            .max(Comparator.comparingInt(objectiveCode -> objectiveCode.number()))
            .map(objectiveCode -> objectiveCode.next())
            .orElse(new ObjectiveCode(this.code, 1));

        Objective objective = Objective.define(id, code, name, description);
        this.objectives.add(objective);
        return objective;
    }

    /**
     * Counts a task defined under one of this plan's activities as open.
     *
     * @param activityId the activity the task was defined under
     * @param taskId     the defined task
     * @throws ActivityNotFoundException if the plan holds no such activity
     */
    public void trackTask(ActivityId activityId, TaskId taskId) {
        this.activity(activityId).trackTask(taskId);
    }

    /**
     * Stops counting a completed task as open under one of this plan's activities.
     *
     * @param activityId the activity the task was defined under
     * @param taskId     the completed task
     * @throws ActivityNotFoundException if the plan holds no such activity
     */
    public void recordTaskCompletion(ActivityId activityId, TaskId taskId) {
        this.activity(activityId).recordTaskCompletion(taskId);
    }

    /** @return whether it has objectives and every one of them is complete */
    public boolean isComplete() {
        return !this.objectives.isEmpty() && this.objectives.stream()
            .allMatch(objective -> objective.isComplete());
    }

    private Activity activity(ActivityId activityId) {
        return this.objectives.stream()
            .flatMap(objective -> objective.activity(activityId).stream())
            .findFirst()
            .orElseThrow(() -> new ActivityNotFoundException(List.of(activityId)));
    }

    @Override
    public PlanId getId() {
        return this.id;
    }

    public PlanCode getCode() {
        return this.code;
    }

    public Name getName() {
        return this.name;
    }

    public Description getDescription() {
        return this.description;
    }

    public List<Objective> getObjectives() {
        return List.copyOf(this.objectives);
    }
}
