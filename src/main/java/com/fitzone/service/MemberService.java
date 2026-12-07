package com.fitzone.service;

import com.fitzone.exception.BusinessRuleException;
import com.fitzone.exception.NotFoundException;
import com.fitzone.exception.ValidationException;
import com.fitzone.model.Member;
import com.fitzone.repository.MemberRepository;

import java.util.List;
import java.util.regex.Pattern;

/** Requirements R1 (register), R4 (update phone) and R19 (search). */
public class MemberService {

    public static final int MIN_NAME_LENGTH = 3;
    public static final int MAX_NAME_LENGTH = 50;
    public static final int MIN_AGE = 16;
    public static final int MAX_AGE = 65;
    public static final int MIN_KEYWORD_LENGTH = 2;
    public static final int MAX_KEYWORD_LENGTH = 30;

    static final Pattern PHONE_PATTERN = Pattern.compile("07[789]\\d{7}");
    static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final MemberRepository members;

    public MemberService(MemberRepository members) {
        this.members = members;
    }

    /** R1: Register a new member. */
    public Member registerMember(String name, int age, String phone, String email) {
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.length() < MIN_NAME_LENGTH || cleanName.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Name must be 3-50 characters");
        }
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new ValidationException("Age must be between 16 and 65");
        }
        if (!isValidPhone(phone)) {
            throw new ValidationException("Phone must be 10 digits starting with 077, 078 or 079");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Invalid email address");
        }
        if (members.existsByEmail(email)) {
            throw new BusinessRuleException("Email already registered");
        }
        return members.save(cleanName, age, phone, email.toLowerCase());
    }

    /** R4: Update the phone number of an existing member. */
    public Member updatePhone(int memberId, String newPhone) {
        Member member = findMember(memberId);
        if (!isValidPhone(newPhone)) {
            throw new ValidationException("Phone must be 10 digits starting with 077, 078 or 079");
        }
        if (newPhone.equals(member.phone())) {
            throw new BusinessRuleException("New phone is the same as the current phone");
        }
        members.updatePhone(memberId, newPhone);
        return new Member(member.id(), member.name(), member.age(), newPhone, member.email());
    }

    /** R19: Search members by part of their name or email. */
    public List<Member> searchMembers(String keyword) {
        String cleanKeyword = keyword == null ? "" : keyword.trim();
        if (cleanKeyword.length() < MIN_KEYWORD_LENGTH || cleanKeyword.length() > MAX_KEYWORD_LENGTH) {
            throw new ValidationException("Search keyword must be 2-30 characters");
        }
        return members.searchByNameOrEmail(cleanKeyword);
    }

    public Member findMember(int memberId) {
        return members.findById(memberId)
                .orElseThrow(() -> new NotFoundException("Member not found"));
    }

    public List<Member> listMembers() {
        return members.findAll();
    }

    private static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone).matches();
    }
}
