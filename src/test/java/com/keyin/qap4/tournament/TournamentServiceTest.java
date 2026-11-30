package com.keyin.qap4.tournament;

import com.keyin.qap4.member.Member;
import com.keyin.qap4.member.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TournamentServiceTest {
    private TournamentRepository tournaments;
    private MemberRepository members;
    private TournamentService service;

    @BeforeEach
    void setUp() {
        tournaments = mock(TournamentRepository.class);
        members = mock(MemberRepository.class);
        service = new TournamentService(tournaments, members);
    }

    @Test
    void savesRetrievesAndSearchesTournaments() {
        Tournament tournament = new Tournament();
        ReflectionTestUtils.setField(tournament, "id", 1L);
        LocalDate date = LocalDate.of(2026, 7, 29);
        when(tournaments.save(tournament)).thenReturn(tournament);
        when(tournaments.findAll()).thenReturn(List.of(tournament));
        when(tournaments.findById(tournament.getId())).thenReturn(Optional.of(tournament));
        when(tournaments.findByStartDate(date)).thenReturn(List.of(tournament));
        when(tournaments.findByLocationContainingIgnoreCase("golf")).thenReturn(List.of(tournament));

        assertEquals(tournament, service.addTournament(tournament));
        assertEquals(List.of(tournament), service.getTournaments());
        assertEquals(Optional.of(tournament), service.getTournamentById(tournament.getId()));
        assertEquals(List.of(tournament), service.searchByStartDate(date));
        assertEquals(List.of(tournament), service.searchByLocation("golf"));
    }

    @Test
    void registersMemberAndRejectsDuplicate() {
        Tournament tournament = new Tournament();
        Member member = new Member();
        ReflectionTestUtils.setField(tournament, "id", 1L);
        ReflectionTestUtils.setField(member, "id", 2L);
        when(tournaments.findById(tournament.getId())).thenReturn(Optional.of(tournament));
        when(members.findById(member.getId())).thenReturn(Optional.of(member));
        when(tournaments.save(tournament)).thenReturn(tournament);

        assertEquals(tournament, service.registerMember(tournament.getId(), member.getId()));
        assertEquals(List.of(member), tournament.getParticipatingMembers());
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.registerMember(tournament.getId(), member.getId()));
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(tournaments).save(tournament);
    }

    @Test
    void rejectsMissingTournamentOrMember() {
        Tournament tournament = new Tournament();
        ReflectionTestUtils.setField(tournament, "id", 1L);
        when(tournaments.findById(tournament.getId())).thenReturn(Optional.of(tournament));
        ResponseStatusException missingTournament = assertThrows(ResponseStatusException.class,
                () -> service.registerMember(-1, 1));
        ResponseStatusException missingMember = assertThrows(ResponseStatusException.class,
                () -> service.registerMember(tournament.getId(), -1));
        assertEquals(HttpStatus.NOT_FOUND, missingTournament.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, missingMember.getStatusCode());
        verify(tournaments, never()).save(tournament);
    }
}
