package lat.soulware.poi.planning.application.commands.plan;

import org.springframework.stereotype.Service;

import lat.soulware.poi.planning.application.commands.plan.handlers.RegisterPlanHandler;
import lat.soulware.poi.planning.application.commands.plan.handlers.RecordTaskCompletionHandler;
import lat.soulware.poi.planning.application.commands.plan.handlers.TrackTaskHandler;
import lat.soulware.poi.planning.application.commands.plan.intent.RegisterPlan;
import lat.soulware.poi.planning.application.commands.plan.intent.RecordTaskCompletion;
import lat.soulware.poi.planning.application.commands.plan.intent.TrackTask;
import lat.soulware.poi.planning.domain.model.valueobjects.PlanId;
import lat.soulware.poi.shared.application.commands.CommandService;

/**
 * The write entry point for plans, registered whole with their objectives and activities, and for
 * the tasks each activity still has open.
 */
@Service
public class PlanCommandService implements CommandService {

    private final RegisterPlanHandler registerPlanHandler;
    private final TrackTaskHandler trackTaskHandler;
    private final RecordTaskCompletionHandler recordTaskCompletionHandler;

    public PlanCommandService(
        RegisterPlanHandler registerPlanHandler,
        TrackTaskHandler trackTaskHandler,
        RecordTaskCompletionHandler recordTaskCompletionHandler
    ) {
        this.registerPlanHandler = registerPlanHandler;
        this.trackTaskHandler = trackTaskHandler;
        this.recordTaskCompletionHandler = recordTaskCompletionHandler;
    }

    public PlanId register(RegisterPlan command) {
        return this.registerPlanHandler.handle(command);
    }

    public void trackTask(TrackTask command) {
        this.trackTaskHandler.handle(command);
    }

    public void recordTaskCompletion(RecordTaskCompletion command) {
        this.recordTaskCompletionHandler.handle(command);
    }
}
