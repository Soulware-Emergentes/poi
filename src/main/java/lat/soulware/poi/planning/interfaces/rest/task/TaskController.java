package lat.soulware.poi.planning.interfaces.rest.task;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;

import lat.soulware.poi.planning.application.commands.task.TaskCommandService;
import lat.soulware.poi.planning.application.queries.tasks.TaskQueryService;
import lat.soulware.poi.planning.interfaces.rest.task.mappers.TaskWireMapper;
import lat.soulware.poi.planning.interfaces.rest.task.requests.RegisterDeliveryRequest;
import lat.soulware.poi.planning.interfaces.rest.task.requests.RelinkDeliveryRequest;
import lat.soulware.poi.planning.interfaces.rest.task.requests.ReviewedDeliveryRequest;
import lat.soulware.poi.planning.interfaces.rest.task.responses.PendingTasksResponse;
import lat.soulware.poi.planning.interfaces.rest.task.responses.TaskResponse;
import lat.soulware.poi.planning.interfaces.rest.task.responses.TasksPageResponse;
import lat.soulware.poi.shared.interfaces.rest.security.Caller;

/**
 * The tasks of the operational plan, of every kind, with what every kind has: people page through
 * them, a planner, an analyst or an admin through every task and a member through their own. Each
 * kind is defined and read with what it adds under its own resource, such as
 * {@code /api/v1/beneficiary-follow-ups}.
 *
 * <p>Other systems deliver them. A delivery is registered when
 * work is submitted, which takes the task off the pending list, and reviewed later: confirmed, which
 * completes the task, or rejected, which puts it back. Each names the submission that made the
 * delivery, so a request sent again changes nothing. A delivery can also be relinked to the task its
 * evidence belongs to, swapping with the delivery that task held; the answer is the task the delivery
 * left, which names the swapped submission when there was one.
 *
 * <p>Registering, confirming and rejecting a delivery answer with the task as it stands afterward.
 */
@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskCommandService taskCommandService;
    private final TaskQueryService taskQueryService;

    public TaskController(
        TaskCommandService taskCommandService,
        TaskQueryService taskQueryService
    ) {
        this.taskCommandService = taskCommandService;
        this.taskQueryService = taskQueryService;
    }

    @Operation(summary = "Returns a paginated set of tasks: every task to a planner, an analyst or an admin, "
        + "and a member's own to a member")
    @GetMapping
    public TasksPageResponse page(
        Caller caller,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String code,
        @RequestParam(required = false) String activityCode,
        @RequestParam(required = false) UUID responsibleId,
        @RequestParam(defaultValue = "executionDate") String sort,
        @RequestParam(defaultValue = "desc") String direction,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return TaskWireMapper.toTasksPageResponse(this.taskQueryService.page(
            TaskWireMapper.toTasksPage(caller, status, code, activityCode, responsibleId, sort, direction, page, size)
        ));
    }

    @Operation(summary = "Returns the pending tasks, optionally those of a given activity")
    @GetMapping("/pending")
    public PendingTasksResponse pending(@RequestParam(required = false) String activityCode) {
        return TaskWireMapper.toPendingTasksResponse(
            this.taskQueryService.pending(TaskWireMapper.toPendingTasks(activityCode))
        );
    }

    @Operation(summary = "Returns a task by its code")
    @GetMapping("/{taskCode}")
    public TaskResponse task(@PathVariable String taskCode) {
        return TaskWireMapper.toTaskResponse(this.taskQueryService.task(TaskWireMapper.toTaskByCode(taskCode)));
    }

    @Operation(summary = "Registers a delivery for a task and returns the task")
    @PostMapping("/{taskCode}/delivery")
    public TaskResponse registerDelivery(@PathVariable String taskCode, @RequestBody RegisterDeliveryRequest request) {
        this.taskCommandService.registerDelivery(TaskWireMapper.toRegisterTaskDelivery(taskCode, request));

        return this.task(taskCode);
    }

    @Operation(summary = "Completes a task whose delivery was confirmed and returns it")
    @PostMapping("/{taskCode}/completion")
    public TaskResponse complete(@PathVariable String taskCode, @RequestBody ReviewedDeliveryRequest request) {
        this.taskCommandService.complete(TaskWireMapper.toCompleteTask(taskCode, request));

        return this.task(taskCode);
    }

    @Operation(summary = "Reopens a task whose delivery was rejected and returns it")
    @PostMapping("/{taskCode}/reopening")
    public TaskResponse reopen(@PathVariable String taskCode, @RequestBody ReviewedDeliveryRequest request) {
        this.taskCommandService.reopen(TaskWireMapper.toReopenTask(taskCode, request));

        return this.task(taskCode);
    }

    @Operation(summary = "Relinks a delivery to another task and returns the task it left")
    @PostMapping("/{taskCode}/delivery/relink")
    public TaskResponse relinkDelivery(@PathVariable String taskCode, @RequestBody RelinkDeliveryRequest request) {
        this.taskCommandService.relinkDelivery(TaskWireMapper.toRelinkTaskDelivery(taskCode, request));

        return this.task(request.fromTaskCode());
    }
}
