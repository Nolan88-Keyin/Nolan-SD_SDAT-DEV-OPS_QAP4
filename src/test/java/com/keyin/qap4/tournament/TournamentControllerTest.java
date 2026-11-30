package com.keyin.qap4.tournament;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TournamentControllerTest {
    private TournamentService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(TournamentService.class);
        mvc = MockMvcBuilders.standaloneSetup(new TournamentController(service)).build();
    }

    @Test
    void createsAndRetrievesTournaments() throws Exception {
        Tournament tournament = new Tournament();
        ReflectionTestUtils.setField(tournament, "id", 1L);
        tournament.setLocation("St Johns");
        when(service.addTournament(any(Tournament.class))).thenReturn(tournament);
        when(service.getTournaments()).thenReturn(List.of(tournament));
        when(service.getTournamentById(tournament.getId())).thenReturn(Optional.of(tournament));
        when(service.getTournamentById(-1)).thenReturn(Optional.empty());

        mvc.perform(post("/tournaments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"location\":\"St Johns\"}"))
                .andExpect(status().isCreated())
                .andExpect(content().string(containsString("St Johns")));
        mvc.perform(get("/tournaments")).andExpect(status().isOk())
                .andExpect(content().string(containsString("St Johns")));
        mvc.perform(get("/tournaments/{id}", tournament.getId())).andExpect(status().isOk());
        mvc.perform(get("/tournaments/-1")).andExpect(status().isNotFound());
    }

    @Test
    void routesSearchesAndRegistration() throws Exception {
        Tournament tournament = new Tournament();
        when(service.registerMember(1, 2)).thenReturn(tournament);
        when(service.registerMember(1, 3))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Member already registered"));

        mvc.perform(get("/tournaments/search/date").param("date", "2026-07-29")).andExpect(status().isOk());
        mvc.perform(get("/tournaments/search/location").param("location", "golf")).andExpect(status().isOk());
        mvc.perform(post("/tournaments/1/members/2")).andExpect(status().isOk());
        mvc.perform(post("/tournaments/1/members/3")).andExpect(status().isConflict());
        mvc.perform(get("/tournaments/search/date").param("date", "invalid")).andExpect(status().isBadRequest());

        verify(service).searchByStartDate(LocalDate.of(2026, 7, 29));
        verify(service).searchByLocation("golf");
        verify(service).registerMember(1, 2);
    }
}
