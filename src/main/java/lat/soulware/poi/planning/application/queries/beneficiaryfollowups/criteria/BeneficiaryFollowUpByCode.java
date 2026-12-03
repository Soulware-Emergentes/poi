package lat.soulware.poi.planning.application.queries.beneficiaryfollowups.criteria;

import java.util.UUID;

import lat.soulware.poi.shared.application.queries.criteria.QueryCriteria;

/**
 * One beneficiary follow-up task, named by its code.
 *
 * @param code          the task's code, as written
 * @param responsibleId the person it must be assigned to, null when it may be anyone's
 */
public record BeneficiaryFollowUpByCode(String code, UUID responsibleId) implements QueryCriteria {
}
