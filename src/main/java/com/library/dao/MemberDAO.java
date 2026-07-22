package com.library.dao;

import com.library.model.Member;
import java.util.List;

/**
 * Interface defining operations for Member data access.
 * Demonstrates Abstraction.
 */
public interface MemberDAO {

    void add(Member member);

    void update(Member member);

    void delete(int id);

    Member findById(int id);

    Member findByMemberId(String memberId);

    List<Member> findAll();
}
