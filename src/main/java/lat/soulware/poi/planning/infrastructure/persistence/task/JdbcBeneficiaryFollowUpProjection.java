package lat.soulware.poi.planning.infrastructure.persistence.task;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.criteria.BeneficiaryFollowUpByCode;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.criteria.BeneficiaryFollowUpsPage;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.projections.BeneficiaryFollowUpProjection;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.results.BeneficiaryFollowUpResult;
import lat.soulware.poi.planning.application.queries.beneficiaryfollowups.results.BeneficiaryFollowUpsPageResult;
import lat.soulware.poi.planning.application.queries.tasks.criteria.TaskById;

/** Reads beneficiary follow-up tasks, the rows of the {@code tasks} table of that kind, one at a time or a page at a time. */
@Component
public class JdbcBeneficiaryFollowUpProjection implements BeneficiaryFollowUpProjection {

    private static final String COLUMNS = """
        t.code, t.description, t.status, t.responsible_id, t.submission_id, t.execution_date,
            t.beneficiary_document_type, t.beneficiary_document_number""";

    private static final String FIND_BY_CODE = """
        SELECT %s
        FROM tasks t
        WHERE t.kind = 'BENEFICIARY_FOLLOW_UP' AND t.code = :code
            AND (CAST(:responsibleId AS UUID) IS NULL OR t.responsible_id = :responsibleId)""".formatted(COLUMNS);

    private static final String FIND_BY_ID = """
        SELECT %s
        FROM tasks t
        WHERE t.kind = 'BENEFICIARY_FOLLOW_UP' AND t.id = :id""".formatted(COLUMNS);

    private static final String MATCHING = """
        FROM tasks t
        JOIN activities a ON a.id = t.activity_id
        WHERE t.kind = 'BENEFICIARY_FOLLOW_UP'
            AND (CAST(:status AS VARCHAR) IS NULL OR t.status = :status)
            AND (CAST(:code AS VARCHAR) IS NULL OR lower(t.code) LIKE '%' || lower(:code) || '%')
            AND (CAST(:activityCode AS VARCHAR) IS NULL OR a.code = :activityCode)
            AND (CAST(:documentNumber AS VARCHAR) IS NULL
                OR lower(t.beneficiary_document_number) LIKE '%' || lower(:documentNumber) || '%')
            AND (CAST(:responsibleId AS UUID) IS NULL OR t.responsible_id = :responsibleId)""";

    private static final String COUNT_PAGE = "SELECT count(*) " + MATCHING;

    private static final String FIND_PAGE = """
        SELECT %s
        %s
        ORDER BY %s, t.id
        LIMIT :size OFFSET :offset""";

    /** What each sortable column orders by, as {@link JdbcTaskProjection} orders them. */
    private static final Map<String, String> ORDER_BY = Map.of(
        "code", "t.code %1$s",
        "status", "t.status %1$s",
        "executionDate", "t.execution_date %1$s NULLS LAST"
    );

    private static final RowMapper<BeneficiaryFollowUpResult> FOLLOW_UP = (row, rowNumber) -> new BeneficiaryFollowUpResult(
        row.getString("code"),
        row.getString("description"),
        row.getString("status"),
        row.getObject("responsible_id", UUID.class),
        row.getObject("submission_id", UUID.class),
        row.getObject("execution_date", LocalDate.class),
        row.getString("beneficiary_document_type"),
        row.getString("beneficiary_document_number")
    );

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcBeneficiaryFollowUpProjection(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<BeneficiaryFollowUpResult> findByCode(BeneficiaryFollowUpByCode criteria) {
        MapSqlParameterSource parameters = new MapSqlParameterSource()
            .addValue("code", criteria.code())
            .addValue("responsibleId", criteria.responsibleId());

        return this.jdbc.query(FIND_BY_CODE, parameters, FOLLOW_UP).stream()
            .findFirst();
    }

    @Override
    public Optional<BeneficiaryFollowUpResult> findById(TaskById criteria) {
        MapSqlParameterSource parameters = new MapSqlParameterSource("id", criteria.taskId());

        return this.jdbc.query(FIND_BY_ID, parameters, FOLLOW_UP).stream()
            .findFirst();
    }

    @Override
    public BeneficiaryFollowUpsPageResult findPage(BeneficiaryFollowUpsPage criteria) {
        boolean isDescending = "desc".equalsIgnoreCase(criteria.direction());
        String direction = isDescending ? "DESC" : "ASC";
        String orderBy = ORDER_BY.get(criteria.sort()).formatted(direction);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
            .addValue("status", criteria.status())
            .addValue("code", criteria.code())
            .addValue("activityCode", criteria.activityCode())
            .addValue("documentNumber", criteria.beneficiaryDocumentNumber())
            .addValue("responsibleId", criteria.responsibleId())
            .addValue("size", criteria.size())
            .addValue("offset", (long) criteria.page() * criteria.size());

        long totalElements = this.jdbc.queryForObject(COUNT_PAGE, parameters, Long.class);
        List<BeneficiaryFollowUpResult> content = this.jdbc.query(
            FIND_PAGE.formatted(COLUMNS, MATCHING, orderBy),
            parameters,
            FOLLOW_UP
        );
        int totalPages = (int) Math.ceilDiv(totalElements, criteria.size());

        return new BeneficiaryFollowUpsPageResult(content, totalPages, totalElements, criteria.page(), criteria.size());
    }
}
