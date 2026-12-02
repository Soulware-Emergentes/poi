package lat.soulware.poi.planning.application.queries.beneficiaryfollowups.results;

import java.time.LocalDate;
import java.util.UUID;

import lat.soulware.poi.shared.application.queries.results.QueryResult;

/**
 * A follow-up visit to one beneficiary.
 *
 * @param code                      the task's code, as written
 * @param description               what the task is
 * @param status                    where the task stands, by name
 * @param responsibleId             the staff identity of the person responsible for the visit
 * @param submissionId              the submission whose delivery the task holds, null while it is pending
 * @param executionDate             when the visit was carried out, null while the task is pending
 * @param beneficiaryDocumentType   the kind of legal document of the beneficiary to visit
 * @param beneficiaryDocumentNumber that document's number
 */
public record BeneficiaryFollowUpResult(
    String code,
    String description,
    String status,
    UUID responsibleId,
    UUID submissionId,
    LocalDate executionDate,
    String beneficiaryDocumentType,
    String beneficiaryDocumentNumber
) implements QueryResult {
}
