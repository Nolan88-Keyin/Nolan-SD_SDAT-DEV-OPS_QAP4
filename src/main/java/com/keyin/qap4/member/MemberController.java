package com.keyin.qap4.member;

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
@RequestMapping("/members")
public class MemberController {
    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Member createMember(@RequestBody Member member) {
        return memberService.addMember(member);
    }

    @GetMapping
    public List<Member> getMembers() {
        return memberService.getMembers();
    }

    @GetMapping("/{id}")
    public Member getMemberById(@PathVariable("id") long id) {
        return memberService.getMemberById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));
    }

    @GetMapping("/search/name")
    public List<Member> searchByName(@RequestParam("name") String name) {
        return memberService.searchByName(name);
    }

    @GetMapping("/search/type")
    public List<Member> searchByMembershipType(@RequestParam("type") String type) {
        return memberService.searchByMembershipType(type);
    }

    @GetMapping("/search/phone")
    public List<Member> searchByPhoneNumber(@RequestParam("phone") String phone) {
        return memberService.searchByPhoneNumber(phone);
    }

    @GetMapping("/search/tournament-date")
    public List<Member> searchByTournamentStartDate(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return memberService.searchByTournamentStartDate(date);
    }

}
