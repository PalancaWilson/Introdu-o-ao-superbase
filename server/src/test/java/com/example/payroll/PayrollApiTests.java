package com.example.payroll;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa a API como um cliente real faria: pedidos HTTP com e sem login.
 * Cada teste começa com a base de dados de exemplo acabada de carregar.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PayrollApiTests {

    private static final String NEW_EMPLOYEE_JSON = """
            {"name": "Samwise Gamgee", "role": "gardener"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anyoneCanListEmployeesWithHateoasLinks() throws Exception {
        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.employeeList[0].name").value("Bilbo Baggins"))
                .andExpect(jsonPath("$._embedded.employeeList[0]._links.self.href").exists())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    void unknownEmployeeReturns404() throws Exception {
        mockMvc.perform(get("/employees/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creatingEmployeeWithoutLoginReturns401() throws Exception {
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(NEW_EMPLOYEE_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userCanCreateEmployee() throws Exception {
        mockMvc.perform(post("/employees")
                        .with(httpBasic("user", "password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_EMPLOYEE_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Samwise"))
                .andExpect(jsonPath("$.lastName").value("Gamgee"));
    }

    @Test
    void wrongPasswordReturns401() throws Exception {
        mockMvc.perform(get("/me").with(httpBasic("admin", "wrong")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meReturnsLoggedAccountRoles() throws Exception {
        mockMvc.perform(get("/me").with(httpBasic("admin", "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.roles", hasItem("ADMIN")));
    }

    @Test
    void userCannotDeleteEmployee() throws Exception {
        mockMvc.perform(delete("/employees/1").with(httpBasic("user", "password")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanDeleteEmployee() throws Exception {
        mockMvc.perform(delete("/employees/1").with(httpBasic("admin", "admin")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/employees/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void orderInProgressShowsCancelAndCompleteLinks() throws Exception {
        mockMvc.perform(get("/orders/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$._links.cancel.href").exists())
                .andExpect(jsonPath("$._links.complete.href").exists());
    }

    @Test
    void adminCanCompleteOrderInProgress() throws Exception {
        mockMvc.perform(put("/orders/2/complete").with(httpBasic("admin", "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$._links.complete").doesNotExist());
    }

    @Test
    void completedOrderCannotBeCancelled() throws Exception {
        mockMvc.perform(delete("/orders/1/cancel").with(httpBasic("admin", "admin")))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void userCannotCancelOrder() throws Exception {
        mockMvc.perform(delete("/orders/2/cancel").with(httpBasic("user", "password")))
                .andExpect(status().isForbidden());
    }
}
