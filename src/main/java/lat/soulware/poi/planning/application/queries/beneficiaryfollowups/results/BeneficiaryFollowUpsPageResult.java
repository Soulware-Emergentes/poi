package lat.soulware.poi.planning.application.queries.beneficiaryfollowups.results;

import java.util.List;

import lat.soulware.poi.shared.application.queries.results.QueryResult;

/**
 * One page of beneficiary follow-up tasks.
 *
 * @param content       the tasks on the page, in the order asked for
 * @param totalPages    how many pages the whole selection fills
 * @param totalElements how many tasks the whole selection holds
 * @param actualPage    the page, counted from zero
 * @param pageSize      how many tasks a page holds
 */
public record BeneficiaryFollowUpsPageResult(
    List<BeneficiaryFollowUpResult> content,
    int totalPages,
    long totalElements,
    int actualPage,
    int pageSize
) implements QueryResult {

    public BeneficiaryFollowUpsPageResult {
        content = List.copyOf(content);
    }
}
