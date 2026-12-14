package service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import exception.*;
import model.Member;

/** Business logic for mess members. */
public class MemberService extends BaseService<Member> {

    public MemberService() { super("members.dat"); }

    @Override
    protected Member parse(String[] f) throws EFWBException {
        return new Member(f[0], f[1], f[2], LocalDate.parse(f[3]));
    }

    private List<String> ids() { return items.stream().map(Member::getId).collect(Collectors.toList()); }

    /** Overloaded: joins today. */
    public Member addMember(String name, String phone) throws EFWBException {
        return addMember(name, phone, LocalDate.now());
    }

    public Member addMember(String name, String phone, LocalDate joined) throws EFWBException {
        Member m = new Member(nextId("M", ids()), name, phone, joined);
        ensurePhoneUnique(m.getPhone(), null);
        items.add(m);
        save();
        return m;
    }

    public void updateMember(String id, String name, String phone, LocalDate joined) throws EFWBException {
        Member m = findById(id);
        Member probe = new Member(id, name, phone, joined);   // validates the new values
        ensurePhoneUnique(probe.getPhone(), id);
        m.setName(probe.getName());
        m.setPhone(probe.getPhone());
        m.setJoiningDate(joined);
        save();
    }

    public boolean removeMember(String id) throws DataStorageException {
        boolean removed = items.removeIf(m -> m.getId().equals(id));
        if (removed) save();
        return removed;
    }

    public Member findById(String id) throws MemberNotFoundException {
        for (Member m : items) if (m.getId().equals(id)) return m;
        throw new MemberNotFoundException("No member with id " + id);
    }

    public String nameOf(String id) {
        for (Member m : items) if (m.getId().equals(id)) return m.getName();
        return "Unknown";
    }

    public List<Member> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        if (q.isEmpty()) return getAll();
        return items.stream()
                .filter(m -> m.getName().toLowerCase().contains(q) || m.getPhone().contains(q) || m.getId().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    private void ensurePhoneUnique(String phone, String ignoreId) throws ValidationException {
        for (Member m : items)
            if (m.getPhone().equals(phone) && !m.getId().equals(ignoreId))
                throw new ValidationException("This phone number already belongs to " + m.getName() + ".");
    }
}
