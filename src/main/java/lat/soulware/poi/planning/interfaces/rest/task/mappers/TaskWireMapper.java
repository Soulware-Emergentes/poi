package lat.soulware.poi.planning.interfaces.rest.task.mappers;

import java.util.UUID;

import lat.soulware.poi.planning.application.commands.task.intent.CompleteTask;
import lat.soulware.poi.planning.application.commands.task.intent.RegisterTaskDelivery;
import lat.soulware.poi.planning.application.commands.task.intent.ReopenTask;
import lat.soulware.poi.planning.application.commands.task.intent.RelinkTaskDelivery;
import lat.soulware.poi.planning.application.queries.tasks.criteria.PendingTasks;
import lat.soulware.poi.planning.application.queries.tasks.criteria.TaskByCode;
import lat.soulware.poi.planning.application.queries.tasks.criteria.TasksPage;
import lat.soulware.poi.planning.application.queries.tasks.results.PendingTasksResult;
import lat.soulware.poi.planning.application.queries.tasks.results.TaskResult;
import lat.soulware.poi.planning.application.queries.tasks.results.TasksPageResult;
import lat.soulware.poi.planning.domain.model.valueobjects.ExecutionDate;
import lat.soulware.poi.planning.domain.model.valueobjects.SubmissionId;
import lat.soulware.poi.planning.domain.model.valueobjects.TaskCode;
import lat.soulware.poi.planning.interfaces.rest.task.requests.RegisterDeliveryRequest;
import lat.soulware.poi.planning.interfaces.rest.task.requests.RelinkDeliveryRequest;
import lat.soulware.poi.planning.interfaces.rest.task.requests.ReviewedDeliveryRequest;
import lat.soulware.poi.planning.interfaces.rest.task.responses.PendingTaskResponse;
import lat.soulware.poi.planning.interfaces.rest.task.responses.PendingTasksResponse;
import lat.soulware.poi.planning.interfaces.rest.task.responses.TaskResponse;
import lat.soulware.poi.planning.interfaces.rest.task.responses.TasksPageResponse;
import lat.soulware.poi.shared.interfaces.rest.mappers.WireMapper;
import lat.soulware.poi.shared.interfaces.rest.security.Caller;
import lat.soulware.poi.shared.interfaces.rest.security.Role;

/** Converts what {@code TaskController} receives and answers. */
public final class TaskWireMapper implements WireMapper {

    private TaskWireMapper() {
    }

    /** @see #responsibleSeenBy for whose tasks the caller pages through */
    public static TasksPage toTasksPage(
        Caller caller,
        String status,
        String code,
        String activityCode,
        UUID responsibleId,
        String sort,
        String direction,
        int page,
        int size
    ) {
        return new TasksPage(status, code, activityCode, responsibleSeenBy(caller, responsibleId), sort, direction, page, size);
    }

    /**
     * Whose tasks a caller reads, whatever their kind. A planner, an analyst or an admin reads every
     * task, or those of the person they ask for. A member reads only the tasks they are responsible for.
     *
     * @param caller        who is asking
     * @param responsibleId the person asked for, null for anyone
     * @return the person whose tasks to read, null for anyone's
     * @throws lat.soulware.poi.shared.domain.model.exceptions.NotActingAsRoleException if the caller
     *     acts in none of those roles
     */
    public static UUID responsibleSeenBy(Caller caller, UUID responsibleId) {
        boolean seesEveryTask = caller.actsAs(Role.PLANNER) || caller.actsAs(Role.ANALYST);

        return seesEveryTask
            ? responsibleId
            : caller.actingAs(Role.MEMBER);
    }

    public static PendingTasks toPendingTasks(String activityCode) {
        return new PendingTasks(activityCode);
    }

    public static RegisterTaskDelivery toRegisterTaskDelivery(String taskCode, RegisterDeliveryRequest request) {
        return new RegisterTaskDelivery(
            TaskCode.parse(taskCode),
            new SubmissionId(request.submissionId()),
            new ExecutionDate(request.executionDate())
        );
    }

    public static CompleteTask toCompleteTask(String taskCode, ReviewedDeliveryRequest request) {
        return new CompleteTask(TaskCode.parse(taskCode), new SubmissionId(request.submissionId()));
    }

    public static ReopenTask toReopenTask(String taskCode, ReviewedDeliveryRequest request) {
        return new ReopenTask(TaskCode.parse(taskCode), new SubmissionId(request.submissionId()));
    }

    public static TaskByCode toTaskByCode(String taskCode) {
        return new TaskByCode(taskCode);
    }

    public static RelinkTaskDelivery toRelinkTaskDelivery(String taskCode, RelinkDeliveryRequest request) {
        return new RelinkTaskDelivery(
            TaskCode.parse(taskCode),
            TaskCode.parse(request.fromTaskCode()),
            new SubmissionId(request.submissionId())
        );
    }

    public static TaskResponse toTaskResponse(TaskResult result) {
        return new TaskResponse(
            result.code(),
            result.description(),
            result.kind(),
            result.status(),
            result.responsibleId(),
            result.submissionId(),
            result.executionDate()
        );
    }

    public static TasksPageResponse toTasksPageResponse(TasksPageResult result) {
        return new TasksPageResponse(
            result.content().stream()
                .map(TaskWireMapper::toTaskResponse)
                .toList(),
            result.totalPages(),
            result.totalElements(),
            result.actualPage(),
            result.pageSize()
        );
    }

    public static PendingTasksResponse toPendingTasksResponse(PendingTasksResult result) {
        return new PendingTasksResponse(result.tasks().stream()
            .map(task -> new PendingTaskResponse(
                task.code(),
                task.description(),
                task.activityCode(),
                task.activityDescription(),
                task.measurementUnit()
            ))
            .toList()
        );
    }
}
