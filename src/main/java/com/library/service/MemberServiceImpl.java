package com.library.service;

import com.library.dao.MemberDAO;
import com.library.exception.MemberNotFoundException;
import com.library.model.Member;
import com.library.util.InputValidator;

import java.util.List;

/**
 * Service implementation containing logic for Member accounts administration.
 */
public class MemberServiceImpl implements MemberService {

    private final MemberDAO memberDAO;

    public MemberServiceImpl(MemberDAO memberDAO) {
        this.memberDAO = memberDAO;
    }

    @Override
    public void registerMember(Member member) {
        validateMemberData(member);

        Member existing = memberDAO.findByMemberId(member.getMemberId());
        if (existing != null) {
            throw new IllegalArgumentException("Registration failed: Member ID " + member.getMemberId() + " is already registered.");
        }

        // Email unique check
        for (Member m : memberDAO.findAll()) {
            if (m.getEmail().equalsIgnoreCase(member.getEmail())) {
                throw new IllegalArgumentException("Registration failed: Email address " + member.getEmail() + " is already in use.");
            }
        }

        memberDAO.add(member);
    }

    @Override
    public void updateMember(Member member) throws MemberNotFoundException {
        Member existing = memberDAO.findById(member.getId());
        if (existing == null) {
            throw new MemberNotFoundException("Update failed: Member with database ID " + member.getId() + " not found.");
        }
        validateMemberData(member);

        Member withMemberId = memberDAO.findByMemberId(member.getMemberId());
        if (withMemberId != null && withMemberId.getId() != member.getId()) {
            throw new IllegalArgumentException("Update failed: Member ID " + member.getMemberId() + " is already registered to another member.");
        }

        for (Member m : memberDAO.findAll()) {
            if (m.getEmail().equalsIgnoreCase(member.getEmail()) && m.getId() != member.getId()) {
                throw new IllegalArgumentException("Update failed: Email address " + member.getEmail() + " is already in use by another member.");
            }
        }

        memberDAO.update(member);
    }

    @Override
    public void deleteMember(int id) throws MemberNotFoundException {
        Member existing = memberDAO.findById(id);
        if (existing == null) {
            throw new MemberNotFoundException("Deletion failed: Member with database ID " + id + " not found.");
        }
        memberDAO.delete(id);
    }

    @Override
    public Member getMemberById(int id) throws MemberNotFoundException {
        Member member = memberDAO.findById(id);
        if (member == null) {
            throw new MemberNotFoundException("Member with database ID " + id + " not found.");
        }
        return member;
    }

    @Override
    public Member getMemberByMemberId(String memberId) throws MemberNotFoundException {
        Member member = memberDAO.findByMemberId(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Member with Member ID '" + memberId + "' not found.");
        }
        return member;
    }

    @Override
    public List<Member> getAllMembers() {
        return memberDAO.findAll();
    }

    private void validateMemberData(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member data cannot be empty.");
        }
        if (!InputValidator.isNotEmpty(member.getMemberId())) {
            throw new IllegalArgumentException("Member ID cannot be empty.");
        }
        if (!InputValidator.isNotEmpty(member.getName())) {
            throw new IllegalArgumentException("Member name cannot be empty.");
        }
        if (!InputValidator.isValidEmail(member.getEmail())) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (!InputValidator.isValidPhone(member.getPhone())) {
            throw new IllegalArgumentException("Invalid phone number format. Must contain 10-15 digits.");
        }
        if (member.getRegisteredDate() == null) {
            throw new IllegalArgumentException("Registered date is required.");
        }
    }
}
