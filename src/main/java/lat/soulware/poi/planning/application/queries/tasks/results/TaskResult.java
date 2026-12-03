package lat.soulware.poi.planning.application.queries.tasks.results;

import java.time.LocalDate;
import java.util.UUID;

import lat.soulware.poi.shared.application.queries.results.QueryResult;

/**
 * A task of any kind, with what every kind has.
 *
 * @param code          the task's code, as written
 * @param description   what the task is
 * @param kind          which kind of task it is, by name
 * @param status        where the task stands, by name
 * @param responsibleId the staff identity of the person responsible for the task
 * @param submissionId  the submission whose delivery the task holds, null while it is pending
 * @param executionDate when the delivered work was carried out, null while the task is pending
 */
public record TaskResult(
    String code,
    String description,
    String kind,
    String status,
    UUID responsibleId,
    UUID submissionId,
    LocalDate executionDate
) implements QueryResult {
}
