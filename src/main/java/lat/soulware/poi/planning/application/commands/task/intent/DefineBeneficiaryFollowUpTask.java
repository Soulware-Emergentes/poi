package lat.soulware.poi.planning.application.commands.task.intent;

import lat.soulware.poi.planning.domain.model.valueobjects.ActivityCode;
import lat.soulware.poi.planning.domain.model.valueobjects.ActivityId;
import lat.soulware.poi.planning.domain.model.valueobjects.BeneficiaryLegalDocument;
import lat.soulware.poi.planning.domain.model.valueobjects.Description;
import lat.soulware.poi.planning.domain.model.valueobjects.PersonId;
import lat.soulware.poi.shared.application.commands.intent.CommandIntent;

/**
 * Define a follow-up visit to one beneficiary under an activity, numbered after the activity's last
 * task. It starts pending.
 *
 * @param activityId    the activity it is planned under
 * @param activityCode  that activity's code, which the task's code extends
 * @param description   what the task is
 * @param beneficiary   the legal document of the beneficiary to visit
 * @param responsible   the person responsible for carrying it out
 */
public record DefineBeneficiaryFollowUpTask(
    ActivityId activityId,
    ActivityCode activityCode,
    Description description,
    BeneficiaryLegalDocument beneficiary,
    PersonId responsible
) implements CommandIntent {
}
