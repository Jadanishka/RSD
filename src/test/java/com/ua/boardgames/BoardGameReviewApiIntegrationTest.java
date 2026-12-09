package com.ua.boardgames;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.boardgames.domain.BoardGame;
import com.ua.boardgames.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class BoardGameReviewApiIntegrationTest extends PostgresIntegrationBase {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired BoardGameReviewRepository reviews;
    @Autowired BoardGameRepository games;
    Long gameId;
    String path;
    String body = """
            {"playerName":"Alex","rating":5,"text":"Great game"}
            """;

    @BeforeEach
    void setup() {
        reviews.deleteAll();
        games.deleteAll();
        gameId = games.save(new BoardGame(null,"Chess","Strategy",2,2,30,BigDecimal.TEN,null,"Game")).getId();
        path = "/api/boardgames/" + gameId + "/reviews";
    }

    String create() throws Exception {
        var result = mvc.perform(post(path).contentType("application/json").content(body))
                .andExpect(status().isCreated()).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }

    @Test
    void crud() throws Exception {
        String id = create();
        mvc.perform(get(path + "/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.rating").value(5));
        mvc.perform(put(path + "/" + id).contentType("application/json").content(body.replace("Great game","Updated")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.text").value("Updated"));
        mvc.perform(delete(path + "/" + id)).andExpect(status().isNoContent());
        mvc.perform(get(path + "/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void newestFirst() throws Exception {
        create();
        Thread.sleep(20);
        String second = create();
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(second));
    }

    @Test
    void missingGame() throws Exception {
        mvc.perform(post("/api/boardgames/-1/reviews").contentType("application/json").content(body))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
        assertThat(reviews.count()).isZero();
    }

    @Test
    void invalidReview() throws Exception {
        mvc.perform(post(path).contentType("application/json").content(body.replace("Great game","")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.details.text").exists());
        assertThat(reviews.count()).isZero();
    }

    @Test
    void nestedReplyFilter() throws Exception {
        String id = create();
        create();
        mvc.perform(post(path + "/" + id + "/replies").contentType("application/json")
                .content("""
                        {"playerName":"Sam","text":"Agreed"}
                        """ )).andExpect(status().isCreated()).andExpect(jsonPath("$.replies[0].playerName").value("Sam"));
        mvc.perform(get(path).param("replyAuthor","Sam")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value(id));
    }
}
