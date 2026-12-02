package lat.soulware.poi.planning.application.queries.beneficiaryfollowups.projections;

import java.util.Optional;

import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.criteria.BeneficiaryFollowUpByCode;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.criteria.BeneficiaryFollowUpsPage;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.results.BeneficiaryFollowUpResult;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.results.BeneficiaryFollowUpsPageResult;
import lat.soulware.poi.planning.application.queries.tasks.criteria.TaskById;
import lat.soulware.poi.shared.application.queries.projections.Projection;

/** The beneficiary follow-up tasks the read store holds, one at a time or a page at a time. */
public interface BeneficiaryFollowUpProjection extends Projection {

    /**
     * @param criteria the task to read
     * @return the task, empty when no follow-up task carries that code for that person
     */
    Optional<BeneficiaryFollowUpResult> findByCode(BeneficiaryFollowUpByCode criteria);

    /**
     * @param criteria the task to read
     * @return the task, empty when no follow-up task has that identity
     */
    Optional<BeneficiaryFollowUpResult> findById(TaskById criteria);

    /**
     * @param criteria the page to read, already validated
     * @return the page, with the size of the whole selection
     */
    BeneficiaryFollowUpsPageResult findPage(BeneficiaryFollowUpsPage criteria);
}
