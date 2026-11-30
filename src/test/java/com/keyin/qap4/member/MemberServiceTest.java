package com.keyin.qap4.member;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberServiceTest {
    private MemberRepository repository;
    private MemberService service;

    @BeforeEach
    void setUp() {
        repository = mock(MemberRepository.class);
        service = new MemberService(repository);
    }

    @Test
    void addsAndRetrievesMembers() {
        Member member = new Member();
        ReflectionTestUtils.setField(member, "id", 1L);
        when(repository.save(member)).thenReturn(member);
        when(repository.findAll()).thenReturn(List.of(member));
        when(repository.findById(member.getId())).thenReturn(Optional.of(member));
        when(repository.findById(-1L)).thenReturn(Optional.empty());

        assertEquals(member, service.addMember(member));
        assertEquals(List.of(member), service.getMembers());
        assertEquals(Optional.of(member), service.getMemberById(member.getId()));
        assertEquals(Optional.empty(), service.getMemberById(-1L));
    }

    @Test
    void delegatesAllSearches() {
        Member member = new Member();
        LocalDate date = LocalDate.of(2026, 7, 29);
        when(repository.findByMemberNameContainingIgnoreCase("Alex")).thenReturn(List.of(member));
        when(repository.findByMembershipTypeIgnoreCase("ANNUAL")).thenReturn(List.of(member));
        when(repository.findByMemberPhoneNumber("555-1234")).thenReturn(List.of(member));
        when(repository.findByTournamentStartDate(date)).thenReturn(List.of(member));

        assertEquals(List.of(member), service.searchByName("Alex"));
        assertEquals(List.of(member), service.searchByMembershipType("ANNUAL"));
        assertEquals(List.of(member), service.searchByPhoneNumber("555-1234"));
        assertEquals(List.of(member), service.searchByTournamentStartDate(date));
        verify(repository).findByTournamentStartDate(date);
    }
}
