package lat.soulware.poi.planning.application.queries.tasks;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.criteria.BeneficiaryFollowUpByCode;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.criteria.BeneficiaryFollowUpsPage;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.projections.BeneficiaryFollowUpProjection;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.results.BeneficiaryFollowUpResult;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.results.BeneficiaryFollowUpsPageResult;
import lat.soulware.poi.planning.application.queries.tasks.criteria.PendingTasks;
import lat.soulware.poi.planning.application.queries.tasks.criteria.TaskById;
import lat.soulware.poi.planning.application.queries.tasks.criteria.TaskByCode;
import lat.soulware.poi.planning.application.queries.tasks.criteria.TasksPage;
import lat.soulware.poi.planning.application.queries.tasks.projections.PendingTaskProjection;
import lat.soulware.poi.planning.application.queries.tasks.projections.TaskProjection;
import lat.soulware.poi.planning.application.queries.tasks.results.PendingTasksResult;
import lat.soulware.poi.planning.application.queries.tasks.results.TaskResult;
import lat.soulware.poi.planning.application.queries.tasks.results.TasksPageResult;
import lat.soulware.poi.planning.domain.model.exceptions.TaskNotFoundException;
import lat.soulware.poi.planning.domain.model.exceptions.UnknownTaskCodeException;
import lat.soulware.poi.planning.domain.model.exceptions.UnknownTaskStatusException;
import lat.soulware.poi.planning.domain.model.valueobjects.TaskId;
import lat.soulware.poi.planning.domain.model.valueobjects.TaskStatus;
import lat.soulware.poi.shared.application.queries.QueryService;
import lat.soulware.poi.shared.domain.model.exceptions.InvalidPageException;
import lat.soulware.poi.shared.domain.model.exceptions.InvalidSortDirectionException;
import lat.soulware.poi.shared.domain.model.exceptions.UnsortableColumnException;

/**
 * Answers the reads about tasks: of every kind, with what every kind has, and of each kind, with what
 * that kind adds.
 */
@Service
@Transactional(readOnly = true)
public class TaskQueryService implements QueryService {

    /** The columns a page of tasks sorts by, as the client names them. */
    private static final String SORTABLE = "code, status, executionDate";
    private static final Pattern SORTABLE_COLUMN = Pattern.compile("^(code|status|executionDate)$");
    private static final int MAX_PAGE_SIZE = 100;

    private final PendingTaskProjection pendingTaskProjection;
    private final TaskProjection taskProjection;
    private final BeneficiaryFollowUpProjection beneficiaryFollowUpProjection;

    public TaskQueryService(
        PendingTaskProjection pendingTaskProjection,
        TaskProjection taskProjection,
        BeneficiaryFollowUpProjection beneficiaryFollowUpProjection
    ) {
        this.pendingTaskProjection = pendingTaskProjection;
        this.taskProjection = taskProjection;
        this.beneficiaryFollowUpProjection = beneficiaryFollowUpProjection;
    }

    /**
     * Checks what a page of tasks asks for, whatever kind of task it lists.
     *
     * @param status    the status filter, null for any
     * @param sort      the column to order by
     * @param direction {@code asc} or {@code desc}
     * @param page      the page, counted from zero
     * @param size      how many tasks a page holds
     * @throws UnknownTaskStatusException    if the status names no status a task stands in
     * @throws UnsortableColumnException     if the sort names no sortable column
     * @throws InvalidSortDirectionException if the direction is neither asc nor desc
     * @throws InvalidPageException          if the page is negative or the size out of range
     */
    private static void checkPage(String status, String sort, String direction, int page, int size) {
        boolean namesAStatus = status == null || Arrays.stream(TaskStatus.values())
            .anyMatch(known -> known.name().equals(status));
        if (!namesAStatus) {
            throw new UnknownTaskStatusException(status);
        }
        boolean isSortable = sort != null && SORTABLE_COLUMN.matcher(sort).matches();
        if (!isSortable) {
            throw new UnsortableColumnException(sort, SORTABLE);
        }
        boolean isADirection = "asc".equalsIgnoreCase(direction) || "desc".equalsIgnoreCase(direction);
        if (!isADirection) {
            throw new InvalidSortDirectionException(direction);
        }
        boolean isAPage = page >= 0 && size >= 1 && size <= MAX_PAGE_SIZE;
        if (!isAPage) {
            throw new InvalidPageException(page, size, MAX_PAGE_SIZE);
        }
    }

    public PendingTasksResult pending(PendingTasks criteria) {
        return new PendingTasksResult(this.pendingTaskProjection.findPending(criteria));
    }

    /** @see #checkPage for what a page may not ask for */
    public TasksPageResult page(TasksPage criteria) {
        checkPage(criteria.status(), criteria.sort(), criteria.direction(), criteria.page(), criteria.size());

        return this.taskProjection.findPage(criteria);
    }

    public TaskResult task(TaskByCode criteria) {
        return this.taskProjection.findByCode(criteria)
            .orElseThrow(() -> new UnknownTaskCodeException(criteria.code()));
    }

    /** @see #checkPage for what a page may not ask for */
    public BeneficiaryFollowUpsPageResult beneficiaryFollowUps(BeneficiaryFollowUpsPage criteria) {
        checkPage(criteria.status(), criteria.sort(), criteria.direction(), criteria.page(), criteria.size());

        return this.beneficiaryFollowUpProjection.findPage(criteria);
    }

    public BeneficiaryFollowUpResult beneficiaryFollowUp(TaskById criteria) {
        return this.beneficiaryFollowUpProjection.findById(criteria)
            .orElseThrow(() -> new TaskNotFoundException(List.of(new TaskId(criteria.taskId()))));
    }

    /** @throws UnknownTaskCodeException if no follow-up task carries the code, for that person when one is named */
    public BeneficiaryFollowUpResult beneficiaryFollowUp(BeneficiaryFollowUpByCode criteria) {
        return this.beneficiaryFollowUpProjection.findByCode(criteria)
            .orElseThrow(() -> new UnknownTaskCodeException(criteria.code()));
    }
}
