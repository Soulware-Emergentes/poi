package lat.soulware.poi.planning.interfaces.rest.task;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;

import lat.soulware.poi.planning.application.commands.task.TaskCommandService;
import lat.soulware.poi.planning.application.queries.tasks.TaskQueryService;
import lat.soulware.poi.planning.application.queries.plans.PlanQueryService;
import lat.soulware.poi.planning.domain.model.valueobjects.TaskId;
import lat.soulware.poi.planning.interfaces.rest.task.mappers.BeneficiaryFollowUpWireMapper;
import lat.soulware.poi.planning.interfaces.rest.task.requests.DefineBeneficiaryFollowUpRequest;
import lat.soulware.poi.planning.interfaces.rest.task.responses.BeneficiaryFollowUpResponse;
import lat.soulware.poi.planning.interfaces.rest.task.responses.BeneficiaryFollowUpsPageResponse;
import lat.soulware.poi.shared.interfaces.rest.security.Caller;

/**
 * The beneficiary follow-up tasks: visits to one beneficiary each, by their legal document, assigned
 * to the person responsible for carrying them out. People define them one at a time under an
 * activity, whose code is read from the plans before the task is numbered after it, and page through
 * them with what this kind adds, such as the beneficiary.
 *
 * <p>A planner, an analyst or an admin reads every follow-up task; a member reads only the ones they
 * are responsible for. Their delivery is the same as every other kind's, under {@code /api/v1/tasks}.
 */
@RestController
@RequestMapping("/api/v1/beneficiary-follow-ups")
public class BeneficiaryFollowUpController {

    private final TaskCommandService taskCommandService;
    private final TaskQueryService taskQueryService;
    private final PlanQueryService planQueryService;

    public BeneficiaryFollowUpController(
        TaskCommandService taskCommandService,
        TaskQueryService taskQueryService,
        PlanQueryService planQueryService
    ) {
        this.taskCommandService = taskCommandService;
        this.taskQueryService = taskQueryService;
        this.planQueryService = planQueryService;
    }

    @Operation(summary = "Returns a paginated set of beneficiary follow-up tasks: every one to a planner, an analyst "
        + "or an admin, and a member's own to a member")
    @GetMapping
    public BeneficiaryFollowUpsPageResponse page(
        Caller caller,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String code,
        @RequestParam(required = false) String activityCode,
        @RequestParam(required = false) String beneficiaryDocumentNumber,
        @RequestParam(required = false) UUID responsibleId,
        @RequestParam(defaultValue = "executionDate") String sort,
        @RequestParam(defaultValue = "desc") String direction,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return BeneficiaryFollowUpWireMapper.toBeneficiaryFollowUpsPageResponse(this.taskQueryService.beneficiaryFollowUps(
            BeneficiaryFollowUpWireMapper.toBeneficiaryFollowUpsPage(
                caller, status, code, activityCode, beneficiaryDocumentNumber, responsibleId, sort, direction, page, size
            )
        ));
    }

    @Operation(summary = "Defines a beneficiary follow-up task under an activity and returns it")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BeneficiaryFollowUpResponse define(@RequestBody DefineBeneficiaryFollowUpRequest request) {
        TaskId defined = this.taskCommandService.defineBeneficiaryFollowUp(
            BeneficiaryFollowUpWireMapper.toDefineBeneficiaryFollowUpTask(
                request,
                this.planQueryService.activity(BeneficiaryFollowUpWireMapper.toActivityById(request))
            )
        );

        return BeneficiaryFollowUpWireMapper.toBeneficiaryFollowUpResponse(
            this.taskQueryService.beneficiaryFollowUp(BeneficiaryFollowUpWireMapper.toTaskById(defined))
        );
    }

    @Operation(summary = "Returns a beneficiary follow-up task by its code")
    @GetMapping("/{code}")
    public BeneficiaryFollowUpResponse followUp(Caller caller, @PathVariable String code) {
        return BeneficiaryFollowUpWireMapper.toBeneficiaryFollowUpResponse(
            this.taskQueryService.beneficiaryFollowUp(BeneficiaryFollowUpWireMapper.toBeneficiaryFollowUpByCode(caller, code))
        );
    }
}
