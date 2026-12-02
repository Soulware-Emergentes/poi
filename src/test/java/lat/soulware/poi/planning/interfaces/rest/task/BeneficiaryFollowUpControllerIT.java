package lat.soulware.poi.planning.interfaces.rest.task;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import lat.soulware.poi.support.PostgresIntegrationTest;
import lat.soulware.poi.support.TestTokens;

/**
 * Reads beneficiary follow-up tasks over HTTP, with the beneficiary each is for: a member their own,
 * a planner anyone's.
 *
 * <p>Each test starts from one activity with three pending follow-up tasks, two of them one
 * person's and the third another's.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BeneficiaryFollowUpControllerIT extends PostgresIntegrationTest {

    private static final UUID ONE_PERSON = UUID.fromString("7b3f2a10-5c4d-4e8f-9a1b-2c3d4e5f6a70");
    private static final UUID ANOTHER_PERSON = UUID.fromString("0c9e8d7f-6a5b-4c3d-8e2f-1a0b9c8d7e6f");
    private static final String FIRST = "2025-2030-01-03-0001";
    private static final String SECOND = "2025-2030-01-03-0002";
    private static final String OTHERS = "2025-2030-01-03-0003";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void seedThreeFollowUps() {
        this.jdbc.update("DELETE FROM tasks");
        this.jdbc.update("DELETE FROM activities");
        this.jdbc.update("DELETE FROM objectives");
        this.jdbc.update("DELETE FROM plans");

        UUID plan = UUID.randomUUID();
        UUID objective = UUID.randomUUID();
        UUID activity = UUID.randomUUID();
        this.jdbc.update("""
            INSERT INTO plans (id, code, name, description)
            VALUES (?, '2025-2030', 'Plan 2025-2030', 'Plan operativo institucional 2025-2030')""", plan);
        this.jdbc.update("""
            INSERT INTO objectives (id, plan_id, code, name, description)
            VALUES (?, ?, '2025-2030-01', 'Monitoreo', 'Monitoreo de beneficiarios')""", objective, plan);
        this.jdbc.update("""
            INSERT INTO activities (id, objective_id, code, name, description, measurement_unit, target)
            VALUES (?, ?, '2025-2030-01-03', 'Seguimiento a beneficiarios',
                'Visitas de seguimiento a beneficiarios', 'beneficiarios con visita de seguimiento', 2500)""",
            activity, objective
        );
        this.storeFollowUp(activity, FIRST, "DNI", "12345678", ONE_PERSON);
        this.storeFollowUp(activity, SECOND, "FOREIGNER_ID_CARD", "X98765432", ONE_PERSON);
        this.storeFollowUp(activity, OTHERS, "DNI", "87654321", ANOTHER_PERSON);
    }

    @Test
    void aMemberListsTheirOwnFollowUpsWithTheBeneficiaryEachIsFor() throws Exception {
        String member = "Bearer " + TestTokens.person(ONE_PERSON, "member");

        this.mockMvc.perform(get("/api/v1/beneficiary-follow-ups")
                .param("status", "PENDING")
                .param("sort", "code")
                .param("direction", "asc")
                .header("Authorization", member)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(2))
            .andExpect(jsonPath("$.content[0].code").value(FIRST))
            .andExpect(jsonPath("$.content[0].kind").value("BENEFICIARY_FOLLOW_UP"))
            .andExpect(jsonPath("$.content[0].beneficiary.documentType").value("DNI"))
            .andExpect(jsonPath("$.content[0].beneficiary.documentNumber").value("12345678"))
            .andExpect(jsonPath("$.content[1].beneficiary.documentType").value("FOREIGNER_ID_CARD"));
    }

    @Test
    void followUpsAreFoundByTheBeneficiarysDocument() throws Exception {
        String member = "Bearer " + TestTokens.person(ONE_PERSON, "member");

        this.mockMvc.perform(get("/api/v1/beneficiary-follow-ups")
                .param("beneficiaryDocumentNumber", "x987")
                .header("Authorization", member)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].code").value(SECOND));
    }

    @Test
    void aPlannerListsEveryonesFollowUpsOrThoseOfOnePerson() throws Exception {
        String planner = "Bearer " + TestTokens.person(UUID.randomUUID(), "planner");

        this.mockMvc.perform(get("/api/v1/beneficiary-follow-ups").header("Authorization", planner))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(3));
        this.mockMvc.perform(get("/api/v1/beneficiary-follow-ups")
                .param("responsibleId", ANOTHER_PERSON.toString())
                .header("Authorization", planner)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].code").value(OTHERS));
    }

    @Test
    void aMemberReadsTheirOwnFollowUpButNotSomeoneElses() throws Exception {
        String member = "Bearer " + TestTokens.person(ONE_PERSON, "member");

        this.mockMvc.perform(get("/api/v1/beneficiary-follow-ups/{code}", FIRST).header("Authorization", member))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.beneficiary.documentNumber").value("12345678"));
        this.mockMvc.perform(get("/api/v1/beneficiary-follow-ups/{code}", OTHERS).header("Authorization", member))
            .andExpect(status().isNotFound());
    }

    @Test
    void aServiceCannotReadFollowUps() throws Exception {
        String service = "Bearer " + TestTokens.service("tasks.read", "tasks.write");

        this.mockMvc.perform(get("/api/v1/beneficiary-follow-ups").header("Authorization", service))
            .andExpect(status().isForbidden());
    }

    private void storeFollowUp(UUID activity, String code, String documentType, String documentNumber, UUID responsible) {
        this.jdbc.update("""
            INSERT INTO tasks (id, activity_id, code, description, kind, status,
                beneficiary_document_type, beneficiary_document_number, responsible_id)
            VALUES (?, ?, ?, 'Visita de seguimiento', 'BENEFICIARY_FOLLOW_UP', 'PENDING', ?, ?, ?)""",
            UUID.randomUUID(), activity, code, documentType, documentNumber, responsible
        );
    }
}
