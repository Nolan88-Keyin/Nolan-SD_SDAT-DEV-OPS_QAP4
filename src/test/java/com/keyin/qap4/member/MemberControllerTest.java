package com.keyin.qap4.member;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.util.ReflectionTestUtils;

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

class MemberControllerTest {
    private MemberService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(MemberService.class);
        mvc = MockMvcBuilders.standaloneSetup(new MemberController(service)).build();
    }

    @Test
    void createsMember() throws Exception {
        Member saved = new Member();
        saved.setMemberName("Alex");
        when(service.addMember(any(Member.class))).thenReturn(saved);

        mvc.perform(post("/members").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"memberName\":\"Alex\"}"))
                .andExpect(status().isCreated())
                .andExpect(content().string(containsString("\"memberName\":\"Alex\"")));
    }

    @Test
    void retrievesMembersAndReturnsNotFound() throws Exception {
        Member member = new Member();
        ReflectionTestUtils.setField(member, "id", 1L);
        member.setMemberName("Alex");
        when(service.getMembers()).thenReturn(List.of(member));
        when(service.getMemberById(member.getId())).thenReturn(Optional.of(member));
        when(service.getMemberById(-1)).thenReturn(Optional.empty());

        mvc.perform(get("/members")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Alex")));
        mvc.perform(get("/members/{id}", member.getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString("Alex")));
        mvc.perform(get("/members/-1")).andExpect(status().isNotFound());
    }

    @Test
    void routesEachSearch() throws Exception {
        LocalDate date = LocalDate.of(2026, 7, 29);
        mvc.perform(get("/members/search/name").param("name", "Alex")).andExpect(status().isOk());
        mvc.perform(get("/members/search/type").param("type", "ANNUAL")).andExpect(status().isOk());
        mvc.perform(get("/members/search/phone").param("phone", "555-1234")).andExpect(status().isOk());
        mvc.perform(get("/members/search/tournament-date").param("date", "2026-07-29"))
                .andExpect(status().isOk());

        verify(service).searchByName("Alex");
        verify(service).searchByMembershipType("ANNUAL");
        verify(service).searchByPhoneNumber("555-1234");
        verify(service).searchByTournamentStartDate(date);
    }

    @Test
    void rejectsInvalidSearchParameters() throws Exception {
        mvc.perform(get("/members/search/phone")).andExpect(status().isBadRequest());
        mvc.perform(get("/members/search/tournament-date").param("date", "not-a-date"))
                .andExpect(status().isBadRequest());
    }
}
