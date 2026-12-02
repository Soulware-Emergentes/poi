package lat.soulware.poi.planning.interfaces.rest.task.requests;

import java.util.UUID;

/**
 * A follow-up visit to one beneficiary, to define under an activity. The activity numbers it.
 *
 * @param activityId                the activity it is planned under
 * @param description               what the task is
 * @param beneficiaryDocumentType   the kind of legal document of the beneficiary to visit
 * @param beneficiaryDocumentNumber that document's number
 * @param responsibleId             the staff identity of the person responsible for carrying it out
 */
public record DefineBeneficiaryFollowUpRequest(
    UUID activityId,
    String description,
    String beneficiaryDocumentType,
    String beneficiaryDocumentNumber,
    UUID responsibleId
) {
}
