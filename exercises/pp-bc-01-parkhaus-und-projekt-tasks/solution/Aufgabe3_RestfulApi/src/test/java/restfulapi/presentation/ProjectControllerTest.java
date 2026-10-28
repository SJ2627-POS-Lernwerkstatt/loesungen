package restfulapi.presentation;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import restfulapi.service.*;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    private static final LocalDate DUE = LocalDate.of(2030, 3, 1);
    private static final ProjectView WEB = new ProjectView("WEB", "Website-Relaunch", "Lena Berger", 3);
    private static final ProjectCreateCmd CREATE_WEB = new ProjectCreateCmd("WEB", "Website-Relaunch", "Lena Berger");
    private static final TaskView TASK = new TaskView("WEB-12", "Startseite", "Max Huber", TaskStatus.OPEN, DUE);
    private static final TaskCreateCmd CREATE_TASK = new TaskCreateCmd("Startseite", "Max Huber", DUE);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProjectService projectService;

    @Nested
    class Projects {

        @Test
        void verify_find_all() throws Exception {
            when(projectService.findAll()).thenReturn(List.of(WEB));

            mockMvc.perform(get("/api/projects"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].key").value("WEB"))
                    .andExpect(jsonPath("$[0].open-tasks").value(3));
        }

        @Test
        void verify_find_all_empty() throws Exception {
            when(projectService.findAll()).thenReturn(List.of());

            mockMvc.perform(get("/api/projects"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void verify_find_one() throws Exception {
            when(projectService.findByKey("WEB")).thenReturn(Optional.of(WEB));

            mockMvc.perform(get("/api/projects/WEB"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Website-Relaunch"))
                    .andExpect(jsonPath("$.owner").value("Lena Berger"));
        }

        @Test
        void verify_find_one_not_found() throws Exception {
            when(projectService.findByKey("APP")).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/projects/APP"))
                    .andExpect(status().isNotFound());
        }

        @Test
        void verify_create() throws Exception {
            when(projectService.create(CREATE_WEB)).thenReturn(new ProjectView("WEB", "Website-Relaunch", "Lena Berger", 0));

            mockMvc.perform(post("/api/projects")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(CREATE_WEB)))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", endsWith("/api/projects/WEB")))
                    .andExpect(jsonPath("$.open-tasks").value(0));
        }

        @Test
        void verify_create_invalid() throws Exception {
            mockMvc.perform(post("/api/projects")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"key": "web1", "name": "", "owner": "Lena Berger"}"""))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("key")))
                    .andExpect(jsonPath("$.detail", containsString("name")))
                    .andExpect(jsonPath("$.reference", notNullValue()));
            verifyNoInteractions(projectService);
        }

        @Test
        void verify_create_existing_key() throws Exception {
            when(projectService.create(CREATE_WEB)).thenThrow(new ProjectExistsException("WEB"));

            mockMvc.perform(post("/api/projects")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(CREATE_WEB)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.detail").value("project already exists: WEB"))
                    .andExpect(jsonPath("$.reference", notNullValue()));
        }

        @Test
        void verify_delete() throws Exception {
            mockMvc.perform(delete("/api/projects/WEB"))
                    .andExpect(status().isNoContent());
            verify(projectService).delete("WEB");
        }

        @Test
        void verify_delete_with_open_tasks() throws Exception {
            doThrow(new ProjectHasOpenTasksException("WEB", 3)).when(projectService).delete("WEB");

            mockMvc.perform(delete("/api/projects/WEB"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.detail").value("project WEB still has 3 open tasks"));
        }

        @Test
        void verify_delete_unknown() throws Exception {
            doThrow(new ProjectNotFoundException("APP")).when(projectService).delete("APP");

            mockMvc.perform(delete("/api/projects/APP"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.reference", notNullValue()));
        }
    }

    @Nested
    class Tasks {

        @Test
        void verify_tasks() throws Exception {
            when(projectService.tasks("WEB", null)).thenReturn(List.of(TASK));

            mockMvc.perform(get("/api/projects/WEB/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].number").value("WEB-12"))
                    .andExpect(jsonPath("$[0].status").value("OPEN"))
                    .andExpect(jsonPath("$[0].due").value("2030-03-01"));
        }

        @Test
        void verify_tasks_by_status() throws Exception {
            when(projectService.tasks("WEB", TaskStatus.DONE)).thenReturn(List.of());

            mockMvc.perform(get("/api/projects/WEB/tasks").param("status", "DONE"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void verify_tasks_unknown_status() throws Exception {
            mockMvc.perform(get("/api/projects/WEB/tasks").param("status", "LATER"))
                    .andExpect(status().isBadRequest());
            verifyNoInteractions(projectService);
        }

        @Test
        void verify_tasks_unknown_project() throws Exception {
            when(projectService.tasks("APP", null)).thenThrow(new ProjectNotFoundException("APP"));

            mockMvc.perform(get("/api/projects/APP/tasks"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("project not found: APP"));
        }

        @Test
        void verify_task() throws Exception {
            when(projectService.task("WEB", "WEB-12")).thenReturn(TASK);

            mockMvc.perform(get("/api/projects/WEB/tasks/WEB-12"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.assignee").value("Max Huber"));
        }

        @Test
        void verify_task_of_other_project() throws Exception {
            when(projectService.task("APP", "WEB-12")).thenThrow(new TaskNotFoundException("APP", "WEB-12"));

            mockMvc.perform(get("/api/projects/APP/tasks/WEB-12"))
                    .andExpect(status().isNotFound());
        }

        @Test
        void verify_add_task() throws Exception {
            when(projectService.addTask("WEB", CREATE_TASK)).thenReturn(TASK);

            mockMvc.perform(post("/api/projects/WEB/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(CREATE_TASK)))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", endsWith("/api/projects/WEB/tasks/WEB-12")))
                    .andExpect(jsonPath("$.status").value("OPEN"));
        }

        @Test
        void verify_add_task_without_assignee() throws Exception {
            TaskCreateCmd unassigned = new TaskCreateCmd("Impressum", null, DUE);
            when(projectService.addTask("WEB", unassigned))
                    .thenReturn(new TaskView("WEB-13", "Impressum", null, TaskStatus.OPEN, DUE));

            mockMvc.perform(post("/api/projects/WEB/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"title": "Impressum", "due": "2030-03-01"}"""))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.assignee").doesNotExist());
        }

        @Test
        void verify_add_task_invalid() throws Exception {
            mockMvc.perform(post("/api/projects/WEB/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"title": " ", "due": "2020-01-01"}"""))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("title")))
                    .andExpect(jsonPath("$.detail", containsString("due")));
            verifyNoInteractions(projectService);
        }

        @Test
        void verify_change_status() throws Exception {
            when(projectService.changeStatus("WEB", "WEB-12", new TaskStatusCmd(TaskStatus.DONE)))
                    .thenReturn(new TaskView("WEB-12", "Startseite", "Max Huber", TaskStatus.DONE, DUE));

            mockMvc.perform(patch("/api/projects/WEB/tasks/WEB-12")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"status": "DONE"}"""))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("DONE"));
        }

        @Test
        void verify_change_status_not_allowed() throws Exception {
            when(projectService.changeStatus(any(), any(), any()))
                    .thenThrow(new InvalidStatusChangeException("WEB-12", TaskStatus.DONE, TaskStatus.OPEN));

            mockMvc.perform(patch("/api/projects/WEB/tasks/WEB-12")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"status": "OPEN"}"""))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.detail").value("task WEB-12: DONE -> OPEN is not allowed"));
        }

        @Test
        void verify_change_status_missing_or_unknown() throws Exception {
            mockMvc.perform(patch("/api/projects/WEB/tasks/WEB-12")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("status")));
            mockMvc.perform(patch("/api/projects/WEB/tasks/WEB-12")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"status": "LATER"}"""))
                    .andExpect(status().isBadRequest());
            verifyNoInteractions(projectService);
        }
    }

    @Test
    void verify_unexpected_error() throws Exception {
        when(projectService.findAll()).thenThrow(new IllegalStateException("database down"));

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("unexpected error"))
                .andExpect(jsonPath("$.reference", notNullValue()));
    }
}
