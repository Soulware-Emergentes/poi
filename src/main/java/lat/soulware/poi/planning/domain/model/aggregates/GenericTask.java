package lat.soulware.poi.planning.domain.model.aggregates;

import lat.soulware.poi.planning.domain.model.valueobjects.ActivityId;
import lat.soulware.poi.planning.domain.model.valueobjects.Description;
import lat.soulware.poi.planning.domain.model.valueobjects.ExecutionDate;
import lat.soulware.poi.planning.domain.model.valueobjects.PersonId;
import lat.soulware.poi.planning.domain.model.valueobjects.SubmissionId;
import lat.soulware.poi.planning.domain.model.valueobjects.TaskCode;
import lat.soulware.poi.planning.domain.model.valueobjects.TaskId;
import lat.soulware.poi.planning.domain.model.valueobjects.TaskStatus;
import lat.soulware.poi.shared.domain.model.aggregates.PackagedAs;

/**
 * A task planned under an activity with no one it is for, such as a workshop, a delivery of
 * supplies or an assembly, assigned to the person responsible for carrying it out.
 */
@PackagedAs("task")
public class GenericTask extends Task {

    private GenericTask(
        TaskId id,
        ActivityId activityId,
        TaskCode code,
        Description description,
        PersonId responsible,
        TaskStatus status,
        SubmissionId submissionId,
        ExecutionDate executionDate
    ) {
        super(id, activityId, code, description, responsible, status, submissionId, executionDate);
    }

    /**
     * Rebuilds a task already defined, in whatever status it reached.
     *
     * @param id            the task's identity
     * @param activityId    the activity the task is planned under
     * @param code          the task's business identity
     * @param description   what the task is
     * @param responsible   the person responsible for carrying it out
     * @param status        where the task stands
     * @param submissionId  the submission that made the delivery, null while it is pending
     * @param executionDate when it was carried out, null while it is pending
     * @return the task as stored
     */
    public static GenericTask reconstitute(
        TaskId id,
        ActivityId activityId,
        TaskCode code,
        Description description,
        PersonId responsible,
        TaskStatus status,
        SubmissionId submissionId,
        ExecutionDate executionDate
    ) {
        return new GenericTask(id, activityId, code, description, responsible, status, submissionId, executionDate);
    }
}
