package edu.oakland.csi3370;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

// springboot and calls rest endpoints
@SpringBootTest(classes = RestApiApplication.class)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RestApiTest {

    private static final String STAFF = "3";
    private static final String STUDENT = "1";
    private static final String FACULTY = "2";

    @Autowired
    private MockMvc mvc;


    @Test
    void listEquipment_returnsAllSampleItems() throws Exception {
        mvc.perform(get("/api/equipment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(8)));
    }

    @Test
    void searchEquipment_byTypeAndAvailableOnly() throws Exception {
        mvc.perform(get("/api/equipment").param("type", "Laptop").param("availableOnly", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Dell XPS 15"));
    }

    @Test
    void getEquipment_unknownId_returns404WithMessage() throws Exception {
        mvc.perform(get("/api/equipment/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Equipment 999 not found"));
    }

    @Test
    void getAvailability_ofCheckedOutItem() throws Exception {
        mvc.perform(get("/api/equipment/102/availability"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CHECKED_OUT"))
                .andExpect(jsonPath("$.availableForReservation").value(false));
    }

    @Test
    void addEquipment_asStaff_returns201() throws Exception {
        mvc.perform(post("/api/equipment").header("X-Staff-Id", STAFF)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentId\": 109, \"name\": \"GoPro Hero 12\", \"type\": \"Camera\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.equipmentId").value(109))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        mvc.perform(get("/api/equipment/109")).andExpect(status().isOk());
    }

    @Test
    void addEquipment_asStudent_returns403() throws Exception {
        mvc.perform(post("/api/equipment").header("X-Staff-Id", STUDENT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentId\": 109, \"name\": \"GoPro\", \"type\": \"Camera\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void addEquipment_missingName_returns400() throws Exception {
        mvc.perform(post("/api/equipment").header("X-Staff-Id", STAFF)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentId\": 109, \"type\": \"Camera\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addEquipment_withoutStaffHeader_returns400() throws Exception {
        mvc.perform(post("/api/equipment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentId\": 109, \"name\": \"GoPro\", \"type\": \"Camera\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Missing request header X-Staff-Id"));
    }

    @Test
    void updateEquipment_asStaff_changesName() throws Exception {
        mvc.perform(put("/api/equipment/101").header("X-Staff-Id", STAFF)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Canon EOS R5 (Kit)\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Canon EOS R5 (Kit)"))
                .andExpect(jsonPath("$.type").value("Camera"));
    }


    @Test
    void reservation_createGetListCancel() throws Exception {
        String body = mvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\": 2, \"equipmentId\": 101}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.equipmentName").value("Canon EOS R5"))
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(body, "$.reservationId")).longValue();

        mvc.perform(get("/api/reservations/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(2));

        mvc.perform(get("/api/reservations").param("userId", FACULTY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(get("/api/equipment/101/availability"))
                .andExpect(jsonPath("$.status").value("RESERVED"));

        mvc.perform(delete("/api/reservations/" + id).header("X-User-Id", FACULTY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mvc.perform(get("/api/equipment/101/availability"))
                .andExpect(jsonPath("$.availableForReservation").value(true));
    }

    @Test
    void reserveCheckedOutItem_returns409() throws Exception {
        mvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\": 1, \"equipmentId\": 102}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    void cancelSomeoneElsesReservation_returns403() throws Exception {
        String body = mvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\": 2, \"equipmentId\": 103}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(body, "$.reservationId")).longValue();

        mvc.perform(delete("/api/reservations/" + id).header("X-User-Id", STUDENT))
                .andExpect(status().isForbidden());
    }

    @Test
    void getReservation_unknownId_returns404() throws Exception {
        mvc.perform(get("/api/reservations/999"))
                .andExpect(status().isNotFound());
    }


    @Test
    void checkoutThenReturn() throws Exception {
        String body = mvc.perform(post("/api/checkouts").header("X-Staff-Id", STAFF)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\": 2, \"equipmentId\": 103}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true))
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(body, "$.checkoutId")).longValue();

        mvc.perform(put("/api/checkouts/" + id + "/return").header("X-Staff-Id", STAFF))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mvc.perform(get("/api/equipment/103/availability"))
                .andExpect(jsonPath("$.availableForReservation").value(true));
    }


    @Test
    void userRoleAndActivity() throws Exception {
        mvc.perform(get("/api/users/1/role"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("STUDENT"));

        mvc.perform(get("/api/users/1/activity"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeCheckoutIds", hasSize(2)));
    }

    @Test
    void unknownUser_returns404() throws Exception {
        mvc.perform(get("/api/users/99/role"))
                .andExpect(status().isNotFound());
    }
}
