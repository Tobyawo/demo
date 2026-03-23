package com.example.secureapi.api;

import com.example.demo.DemoApplication;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = DemoApplication.class)
@AutoConfigureMockMvc
class ResourceControllerIntegrationTest {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	ObjectMapper objectMapper;

	@Test
	void apiRequiresAuthentication() throws Exception {
		mockMvc.perform(get("/api/v1/resources"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser(roles = "USER")
	void createAndGetResource_endToEnd() throws Exception {
		var body = """
				{"name":"  alpha  ","description":"desc"}
				""";
		var result = mockMvc.perform(post("/api/v1/resources")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("alpha"))
				.andExpect(jsonPath("$.description").value("desc"))
				.andReturn();

		var id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();

		mockMvc.perform(get("/api/v1/resources/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("alpha"));
	}
}
