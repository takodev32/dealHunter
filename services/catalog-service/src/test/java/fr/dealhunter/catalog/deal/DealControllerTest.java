package fr.dealhunter.catalog.deal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DealController.class)
class DealControllerTest {

    @Autowired
    MockMvc mvc;
    @MockitoBean
    DealService service;

    @Test
    void returns404ProblemDetailWhenDealNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.get(id)).thenThrow(new DealNotFoundException(id));

        mvc.perform(get("/api/deals/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Deal introuvable"))
                .andExpect(jsonPath("$.status").value(404));
    }
}
