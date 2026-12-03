package lat.soulware.poi.planning.interfaces.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

import lat.soulware.poi.support.PostgresIntegrationTest;
import lat.soulware.poi.support.TestTokens;

/**
 * Registers an approved plan over HTTP the way a planner does from the frontend, whole, then plans
 * tasks under its activities, and reads the plan back whole and the tasks as a list. Each level is
 * numbered by the one above, in the order the plan gives it.
 *
 * <p>Each test starts from empty tables.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PlanningTreeIT extends PostgresIntegrationTest {

    private static final String PLANNER = "Bearer " + TestTokens.person(UUID.randomUUID(), "planner");
    private static final String ANALYST = "Bearer " + TestTokens.person(UUID.randomUUID(), "analyst");

    /** Two objectives, the first pursued through two activities and the second through one. */
    private static final String OBJECTIVES = """
        [
          {"name": "Monitoreo", "description": "Monitoreo de beneficiarios", "activities": [
            {"name": "Seguimiento a beneficiarios", "description": "Visitas de seguimiento a beneficiarios",
             "measurementUnit": "beneficiarios con visita de seguimiento", "target": 2500},
            {"name": "Entrega de insumos", "description": "Entrega de insumos agrícolas",
             "measurementUnit": "kits", "target": 300}
          ]},
          {"name": "Fortalecimiento", "description": "Fortalecimiento de organizaciones", "activities": [
            {"name": "Talleres", "description": "Talleres con productores", "measurementUnit": "talleres", "target": 12}
          ]}
        ]""";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void startFromAnEmptyPlan() {
        this.jdbc.update("DELETE FROM tasks");
        this.jdbc.update("DELETE FROM activities");
        this.jdbc.update("DELETE FROM objectives");
        this.jdbc.update("DELETE FROM plans");
    }

    @Test
    void aPlanIsRegisteredWholeAndAnsweredWithItsTree() throws Exception {
        this.register("2025-2030", OBJECTIVES, PLANNER)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNotEmpty())
            .andExpect(jsonPath("$.code").value("2025-2030"))
            .andExpect(jsonPath("$.objectives[0].code").value("2025-2030-01"))
            .andExpect(jsonPath("$.objectives[0].name").value("Monitoreo"))
            .andExpect(jsonPath("$.objectives[0].activities[0].code").value("2025-2030-01-01"))
            .andExpect(jsonPath("$.objectives[0].activities[0].target").value(2500))
            .andExpect(jsonPath("$.objectives[0].activities[1].code").value("2025-2030-01-02"))
            .andExpect(jsonPath("$.objectives[1].code").value("2025-2030-02"))
            .andExpect(jsonPath("$.objectives[1].activities[0].code").value("2025-2030-02-01"));
    }

    @Test
    void tasksAreNumberedUnderTheActivityOfTheRegisteredPlan() throws Exception {
        String activityId = this.firstActivityOf(this.register("2025-2030", OBJECTIVES, PLANNER));

        this.defineTask(activityId)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.code").value("2025-2030-01-01-0001"))
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.kind").value("BENEFICIARY_FOLLOW_UP"))
            .andExpect(jsonPath("$.beneficiary.documentType").value("DNI"))
            .andExpect(jsonPath("$.beneficiary.documentNumber").value("12345678"))
            .andExpect(jsonPath("$.responsibleId").value("7b3f2a10-5c4d-4e8f-9a1b-2c3d4e5f6a70"));
        this.defineTask(activityId);

        this.list("/api/v1/plans")
            .andExpect(jsonPath("$.plans[0].code").value("2025-2030"))
            .andExpect(jsonPath("$.plans[0].objectives[1].code").value("2025-2030-02"));
        this.list("/api/v1/tasks?sort=code&direction=asc")
            .andExpect(jsonPath("$.content[0].code").value("2025-2030-01-01-0001"))
            .andExpect(jsonPath("$.content[1].code").value("2025-2030-01-01-0002"))
            .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void aPlanWithoutObjectivesIsRefused() throws Exception {
        this.register("2025-2030", "[]", PLANNER)
            .andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.message").value("A plan must be registered with at least one objective."));
        this.list("/api/v1/plans").andExpect(jsonPath("$.plans").isEmpty());
    }

    @Test
    void anObjectiveWithoutActivitiesIsRefused() throws Exception {
        this.register("2025-2030", """
            [{"name": "Monitoreo", "description": "Monitoreo de beneficiarios", "activities": []}]""", PLANNER)
            .andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.message").value("An objective must be registered with at least one activity."));
        this.list("/api/v1/plans").andExpect(jsonPath("$.plans").isEmpty());
    }

    @Test
    void aTaskUnderAnActivityThatDoesNotExistIsRefused() throws Exception {
        this.register("2025-2030", OBJECTIVES, PLANNER);

        this.defineTask(UUID.randomUUID().toString()).andExpect(status().isNotFound());
    }

    @Test
    void aPlanCodeAlreadyTakenIsRefused() throws Exception {
        this.register("2025-2030", OBJECTIVES, PLANNER).andExpect(status().isCreated());

        this.register("2025-2030", OBJECTIVES, PLANNER)
            .andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void onlyAPlannerRegistersAPlan() throws Exception {
        this.register("2025-2030", OBJECTIVES, ANALYST).andExpect(status().isForbidden());
        this.list("/api/v1/plans").andExpect(jsonPath("$.plans").isEmpty());
    }

    @Test
    void aServiceCannotDefineTasks() throws Exception {
        String service = "Bearer " + TestTokens.service("tasks.read", "tasks.write");

        this.mockMvc.perform(post("/api/v1/beneficiary-follow-ups")
                .header("Authorization", service)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
            )
            .andExpect(status().isForbidden());
    }

    /** Reads the id of the first objective's first activity off what a registration answered with. */
    private String firstActivityOf(ResultActions registered) throws Exception {
        String body = registered.andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

        return JsonPath.read(body, "$.objectives[0].activities[0].id");
    }

    private ResultActions register(String code, String objectives, String authorization) throws Exception {
        return this.send("/api/v1/plans", """
            {"code": "%s", "name": "Plan %s", "description": "Plan operativo institucional %s", "objectives": %s}"""
            .formatted(code, code, code, objectives), authorization
        );
    }

    private ResultActions defineTask(String activityId) throws Exception {
        return this.send("/api/v1/beneficiary-follow-ups", """
            {"activityId": "%s", "description": "Visita de seguimiento", "beneficiaryDocumentType": "DNI", "beneficiaryDocumentNumber": "12345678",
             "responsibleId": "7b3f2a10-5c4d-4e8f-9a1b-2c3d4e5f6a70"}""".formatted(activityId), PLANNER
        );
    }

    private ResultActions send(String path, String body, String authorization) throws Exception {
        return this.mockMvc.perform(post(path)
            .header("Authorization", authorization)
            .contentType(MediaType.APPLICATION_JSON)
            .content(body)
        );
    }

    private ResultActions list(String path) throws Exception {
        return this.mockMvc.perform(get(path).header("Authorization", PLANNER))
            .andExpect(status().isOk());
    }
}
