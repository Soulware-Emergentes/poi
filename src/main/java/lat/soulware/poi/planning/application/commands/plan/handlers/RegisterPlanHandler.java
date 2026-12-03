package lat.soulware.poi.planning.application.commands.plan.handlers;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lat.soulware.poi.planning.application.commands.plan.intent.RegisterPlan;
import lat.soulware.poi.planning.domain.model.aggregates.Plan;
import lat.soulware.poi.planning.domain.model.valueobjects.PlanId;
import lat.soulware.poi.planning.domain.repositories.PlanRepository;
import lat.soulware.poi.shared.application.commands.handlers.CommandHandler;

/** Registers an approved plan, whole, under a code no other plan carries. */
@Service
@Transactional
public class RegisterPlanHandler implements CommandHandler {

    private final PlanRepository planRepository;

    public RegisterPlanHandler(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    public PlanId handle(RegisterPlan command) {
        Optional<Plan> sameCode = this.planRepository.findByCode(command.code());
        Plan plan = Plan.register(
            new PlanId(UUID.randomUUID()),
            command.code(),
            command.name(),
            command.description(),
            command.objectives(),
            sameCode
        );

        return this.planRepository.save(plan).getId();
    }
}
