package lat.soulware.poi.planning.interfaces.rest.task.responses;

import java.time.LocalDate;
import java.util.UUID;

/**
 * A follow-up visit to one beneficiary: what every task has, and the beneficiary it is for.
 *
 * @param code          the task's code
 * @param description   what the task is
 * @param kind          always {@code BENEFICIARY_FOLLOW_UP}
 * @param status        where the task stands
 * @param responsibleId the staff identity of the person responsible for the visit
 * @param submissionId  the submission whose delivery the task holds, null while it is pending
 * @param executionDate when the visit was carried out, null while the task is pending
 * @param beneficiary   the beneficiary to visit
 */
public record BeneficiaryFollowUpResponse(
    String code,
    String description,
    String kind,
    String status,
    UUID responsibleId,
    UUID submissionId,
    LocalDate executionDate,
    BeneficiaryResponse beneficiary
) {
}
