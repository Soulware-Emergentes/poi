package lat.soulware.poi.planning.interfaces.rest.plan;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;

import lat.soulware.poi.planning.application.commands.plan.PlanCommandService;
import lat.soulware.poi.planning.application.queries.plans.PlanQueryService;
import lat.soulware.poi.planning.domain.model.valueobjects.PlanId;
import lat.soulware.poi.planning.interfaces.rest.plan.mappers.PlanWireMapper;
import lat.soulware.poi.planning.interfaces.rest.plan.requests.RegisterPlanRequest;
import lat.soulware.poi.planning.interfaces.rest.plan.responses.PlanResponse;
import lat.soulware.poi.planning.interfaces.rest.plan.responses.PlansResponse;
import lat.soulware.poi.shared.interfaces.rest.security.Caller;

/**
 * The operational plans, with their objectives and activities. A planner registers a plan as it was
 * approved, whole, under a code no other plan carries; its objectives and activities are numbered in
 * the order given, and do not change afterwards. Every plan is listed whole, each level by code.
 *
 * <p>Registering answers with the plan as read back once it is stored.
 */
@RestController
@RequestMapping("/api/v1/plans")
public class PlanController {

    private final PlanCommandService planCommandService;
    private final PlanQueryService planQueryService;

    public PlanController(PlanCommandService planCommandService, PlanQueryService planQueryService) {
        this.planCommandService = planCommandService;
        this.planQueryService = planQueryService;
    }

    @Operation(summary = "Returns every plan with its objectives and activities")
    @GetMapping
    public PlansResponse all() {
        return PlanWireMapper.toPlansResponse(this.planQueryService.all(PlanWireMapper.toAllPlans()));
    }

    @Operation(summary = "Registers an approved plan whole, with its objectives and activities, and returns it")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlanResponse register(@RequestBody RegisterPlanRequest request, Caller caller) {
        PlanId registered = this.planCommandService.register(PlanWireMapper.toRegisterPlan(request, caller));

        return PlanWireMapper.toPlanResponse(this.planQueryService.plan(PlanWireMapper.toPlanById(registered)));
    }
}
