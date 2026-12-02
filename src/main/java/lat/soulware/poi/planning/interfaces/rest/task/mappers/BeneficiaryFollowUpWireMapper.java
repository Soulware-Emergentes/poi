package lat.soulware.poi.planning.interfaces.rest.task.mappers;

import java.util.UUID;

import lat.soulware.poi.planning.application.commands.task.intent.DefineBeneficiaryFollowUpTask;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.criteria.BeneficiaryFollowUpByCode;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.criteria.BeneficiaryFollowUpsPage;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.results.BeneficiaryFollowUpResult;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.results.BeneficiaryFollowUpsPageResult;
import lat.soulware.poi.planning.application.queries.plans.criteria.ActivityById;
import lat.soulware.poi.planning.application.queries.plans.results.ActivityResult;
import lat.soulware.poi.planning.application.queries.tasks.criteria.TaskById;
import lat.soulware.poi.planning.domain.model.valueobjects.ActivityCode;
import lat.soulware.poi.planning.domain.model.valueobjects.ActivityId;
import lat.soulware.poi.planning.domain.model.valueobjects.BeneficiaryLegalDocument;
import lat.soulware.poi.planning.domain.model.valueobjects.Description;
import lat.soulware.poi.planning.domain.model.valueobjects.LegalDocumentType;
import lat.soulware.poi.planning.domain.model.valueobjects.PersonId;
import lat.soulware.poi.planning.domain.model.valueobjects.TaskId;
import lat.soulware.poi.planning.interfaces.rest.task.requests.DefineBeneficiaryFollowUpRequest;
import lat.soulware.poi.planning.interfaces.rest.task.responses.BeneficiaryFollowUpResponse;
import lat.soulware.poi.planning.interfaces.rest.task.responses.BeneficiaryFollowUpsPageResponse;
import lat.soulware.poi.planning.interfaces.rest.task.responses.BeneficiaryResponse;
import lat.soulware.poi.planning.interfaces.rest.task.mappers.TaskWireMapper;
import lat.soulware.poi.shared.interfaces.rest.mappers.WireMapper;
import lat.soulware.poi.shared.interfaces.rest.security.Caller;

/** Converts what {@code BeneficiaryFollowUpController} receives and answers. */
public final class BeneficiaryFollowUpWireMapper implements WireMapper {

    private BeneficiaryFollowUpWireMapper() {
    }

    public static ActivityById toActivityById(DefineBeneficiaryFollowUpRequest request) {
        return new ActivityById(request.activityId());
    }

    public static DefineBeneficiaryFollowUpTask toDefineBeneficiaryFollowUpTask(
        DefineBeneficiaryFollowUpRequest request,
        ActivityResult activity
    ) {
        return new DefineBeneficiaryFollowUpTask(
            new ActivityId(activity.id()),
            ActivityCode.parse(activity.code()),
            new Description(request.description()),
            new BeneficiaryLegalDocument(
                LegalDocumentType.parse(request.beneficiaryDocumentType()),
                request.beneficiaryDocumentNumber()
            ),
            request.responsibleId() == null ? null : new PersonId(request.responsibleId())
        );
    }

    public static TaskById toTaskById(TaskId taskId) {
        return new TaskById(taskId.value());
    }

    /** @see TaskWireMapper#responsibleSeenBy for whose tasks the caller pages through */
    public static BeneficiaryFollowUpsPage toBeneficiaryFollowUpsPage(
        Caller caller,
        String status,
        String code,
        String activityCode,
        String beneficiaryDocumentNumber,
        UUID responsibleId,
        String sort,
        String direction,
        int page,
        int size
    ) {
        return new BeneficiaryFollowUpsPage(
            status,
            code,
            activityCode,
            beneficiaryDocumentNumber,
            TaskWireMapper.responsibleSeenBy(caller, responsibleId),
            sort,
            direction,
            page,
            size
        );
    }

    /** @see TaskWireMapper#responsibleSeenBy for whose task the caller may read */
    public static BeneficiaryFollowUpByCode toBeneficiaryFollowUpByCode(Caller caller, String code) {
        return new BeneficiaryFollowUpByCode(code, TaskWireMapper.responsibleSeenBy(caller, null));
    }

    public static BeneficiaryFollowUpResponse toBeneficiaryFollowUpResponse(BeneficiaryFollowUpResult result) {
        return new BeneficiaryFollowUpResponse(
            result.code(),
            result.description(),
            "BENEFICIARY_FOLLOW_UP",
            result.status(),
            result.responsibleId(),
            result.submissionId(),
            result.executionDate(),
            new BeneficiaryResponse(result.beneficiaryDocumentType(), result.beneficiaryDocumentNumber())
        );
    }

    public static BeneficiaryFollowUpsPageResponse toBeneficiaryFollowUpsPageResponse(
        BeneficiaryFollowUpsPageResult result
    ) {
        return new BeneficiaryFollowUpsPageResponse(
            result.content().stream()
                .map(BeneficiaryFollowUpWireMapper::toBeneficiaryFollowUpResponse)
                .toList(),
            result.totalPages(),
            result.totalElements(),
            result.actualPage(),
            result.pageSize()
        );
    }
}
