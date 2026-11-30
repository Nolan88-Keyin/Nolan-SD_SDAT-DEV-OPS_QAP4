package com.keyin.qap4.member;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findByMemberNameContainingIgnoreCase(String name);

    List<Member> findByMembershipTypeIgnoreCase(String membershipType);

    List<Member> findByMemberPhoneNumber(String phoneNumber);

    @Query(value = """
            SELECT DISTINCT m.*
            FROM members m
            JOIN tournament_members tm ON tm.member_id = m.id
            JOIN tournaments t ON t.id = tm.tournament_id
            WHERE t.start_date = :startDate
            """, nativeQuery = true)
    List<Member> findByTournamentStartDate(@Param("startDate") LocalDate startDate);
}
