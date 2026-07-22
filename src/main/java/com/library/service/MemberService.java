package com.library.service;

import com.library.exception.MemberNotFoundException;
import com.library.model.Member;
import java.util.List;

/**
 * Interface defining services for Member management.
 * Demonstrates Abstraction.
 */
public interface MemberService {

    void registerMember(Member member);

    void updateMember(Member member) throws MemberNotFoundException;

    void deleteMember(int id) throws MemberNotFoundException;

    Member getMemberById(int id) throws MemberNotFoundException;

    Member getMemberByMemberId(String memberId) throws MemberNotFoundException;

    List<Member> getAllMembers();
}
