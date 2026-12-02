package lat.soulware.poi.planning.interfaces.rest.task.responses;

import java.time.LocalDate;
import java.util.UUID;

/**
 * One task of any kind, with what every kind has. What a kind adds is read from that kind's own
 * resource, such as {@code /api/v1/beneficiary-follow-ups}.
 *
 * @param code          the task's code
 * @param description   what the task is
 * @param kind          which kind of task it is, such as {@code BENEFICIARY_FOLLOW_UP}
 * @param status        where the task stands
 * @param responsibleId the staff identity of the person responsible for the task
 * @param submissionId  the submission whose delivery the task holds, null while it is pending
 * @param executionDate when the delivered work was carried out, null while the task is pending
 */
public record TaskResponse(
    String code,
    String description,
    String kind,
    String status,
    UUID responsibleId,
    UUID submissionId,
    LocalDate executionDate
) {
}
