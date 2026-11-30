package com.keyin.qap4.tournament;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/tournaments")
public class TournamentController {
    private final TournamentService tournamentService;

    public TournamentController(TournamentService tournamentService) {
        this.tournamentService = tournamentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Tournament createTournament(@RequestBody Tournament tournament) {
        return tournamentService.addTournament(tournament);
    }

    @GetMapping
    public List<Tournament> getTournaments() {
        return tournamentService.getTournaments();
    }

    @GetMapping("/{id}")
    public Tournament getTournamentById(@PathVariable("id") long id) {
        return tournamentService.getTournamentById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));
    }

    @GetMapping("/search/date")
    public List<Tournament> searchByStartDate(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return tournamentService.searchByStartDate(date);
    }

    @GetMapping("/search/location")
    public List<Tournament> searchByLocation(@RequestParam("location") String location) {
        return tournamentService.searchByLocation(location);
    }

    @PostMapping("/{tournamentId}/members/{memberId}")
    public Tournament registerMember(@PathVariable("tournamentId") long tournamentId,
                                     @PathVariable("memberId") long memberId) {
        return tournamentService.registerMember(tournamentId, memberId);
    }
}
