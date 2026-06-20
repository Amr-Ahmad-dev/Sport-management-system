package sports;

import sports.entities.Club;
import sports.entities.Member;
import sports.entities.Sport;
import sports.trie.Trie;

import java.util.ArrayList;
import java.util.List;

/**
 * DataStore — the single source of truth for the application.
 *
 * Responsibilities
 * ────────────────
 * • Owns the master lists of Sports, Clubs, Members.
 * • Owns both tries (name trie + ID trie) and keeps them in sync.
 * • Provides insert / edit / delete with full cascade logic:
 *     delete sport  → deletes all its clubs → deletes all their members
 *     delete club   → deletes all its members
 *     delete member → standalone removal
 * • Trie cleanup after every delete: nodes are pruned bottom-up.
 */
public class DataStore {

    // ── Master lists ───────────────────────────────────────────────────────────
    private final List<Sport>  sports  = new ArrayList<>();
    private final List<Club>   clubs   = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();

    // ── Tries ──────────────────────────────────────────────────────────────────
    private final Trie nameTrie = new Trie(Trie.TrieType.NAME);
    private final Trie idTrie   = new Trie(Trie.TrieType.ID);

    // ═══════════════════════════════════════════════════════════════════════════
    //  INSERT
    // ═══════════════════════════════════════════════════════════════════════════

    public Sport insertSport(String name, float reputation) {
        Sport s = new Sport(name, reputation);
        sports.add(s);
        nameTrie.insert(s.getSportName(), s);
        idTrie.insert(String.valueOf(s.getSportID()), s);
        return s;
    }

    /**
     * Insert a club.  parentSportName must match an existing Sport exactly
     * (case-insensitive).  Returns null if the parent sport is not found.
     */
    public Club insertClub(String clubName, int clubScore, String parentSportName) {
        Sport parent = findSportByName(parentSportName);
        if (parent == null) return null;

        Club c = new Club(clubName, clubScore, parent);
        parent.addClub(c);
        clubs.add(c);
        nameTrie.insert(c.getClubName(), c);
        idTrie.insert(String.valueOf(c.getClubID()), c);
        return c;
    }

    /**
     * Insert a member.  Both parentSportName and parentClubName must resolve.
     * Returns null on lookup failure.
     */
    public Member insertMember(String memberName, int scoring,
                                String parentSportName, String parentClubName) {
        Sport sport = findSportByName(parentSportName);
        if (sport == null) return null;

        Club club = findClubInSport(sport, parentClubName);
        if (club == null) return null;

        Member m = new Member(memberName, scoring, club);
        club.addMember(m);
        members.add(m);
        nameTrie.insert(m.getMemberName(), m);
        idTrie.insert(String.valueOf(m.getMemberID()), m);
        return m;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  EDIT
    // ═══════════════════════════════════════════════════════════════════════════

    public boolean editSport(Sport s, String newName, float newReputation) {
        // Remove old trie entries
        nameTrie.delete(s.getSportName());
        idTrie.delete(String.valueOf(s.getSportID()));

        s.setSportName(newName);
        s.setReputation(newReputation);

        // Re-insert with new name
        nameTrie.insert(s.getSportName(), s);
        idTrie.insert(String.valueOf(s.getSportID()), s);
        return true;
    }

    public boolean editClub(Club c, String newName, int newScore) {
        nameTrie.delete(c.getClubName());
        idTrie.delete(String.valueOf(c.getClubID()));

        c.setClubName(newName);
        c.setClubScore(newScore);

        nameTrie.insert(c.getClubName(), c);
        idTrie.insert(String.valueOf(c.getClubID()), c);
        return true;
    }

    public boolean editMember(Member m, String newName, int newScore) {
        nameTrie.delete(m.getMemberName());
        idTrie.delete(String.valueOf(m.getMemberID()));

        m.setMemberName(newName);
        m.setScoring(newScore);

        nameTrie.insert(m.getMemberName(), m);
        idTrie.insert(String.valueOf(m.getMemberID()), m);
        return true;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DELETE  (with cascade)
    // ═══════════════════════════════════════════════════════════════════════════

    /** Delete a sport and ALL of its clubs and their members. */
    public void deleteSport(Sport s) {
        // Cascade to clubs (iterate over a copy to avoid ConcurrentModification)
        for (Club c : new ArrayList<>(s.getClubs())) {
            deleteClubInternal(c);
        }
        nameTrie.delete(s.getSportName());
        idTrie.delete(String.valueOf(s.getSportID()));
        sports.remove(s);
    }

    /** Delete a club and ALL of its members. */
    public void deleteClub(Club c) {
        deleteClubInternal(c);
        if (c.getParentSport() != null) {
            c.getParentSport().removeClub(c);
        }
    }

    private void deleteClubInternal(Club c) {
        for (Member m : new ArrayList<>(c.getMembers())) {
            deleteMemberInternal(m);
        }
        nameTrie.delete(c.getClubName());
        idTrie.delete(String.valueOf(c.getClubID()));
        clubs.remove(c);
    }

    /** Delete a single member. */
    public void deleteMember(Member m) {
        deleteMemberInternal(m);
        if (m.getParentClub() != null) {
            m.getParentClub().removeMember(m);
        }
    }

    private void deleteMemberInternal(Member m) {
        nameTrie.delete(m.getMemberName());
        idTrie.delete(String.valueOf(m.getMemberID()));
        members.remove(m);
        if (m.getParentClub() != null) {
            m.getParentClub().removeMember(m);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  LOOKUP HELPERS
    // ═══════════════════════════════════════════════════════════════════════════

    public Sport findSportByName(String name) {
        for (Sport s : sports) {
            if (s.getSportName().equalsIgnoreCase(name)) return s;
        }
        return null;
    }

    public Club findClubInSport(Sport sport, String clubName) {
        for (Club c : sport.getClubs()) {
            if (c.getClubName().equalsIgnoreCase(clubName)) return c;
        }
        return null;
    }

    public Member findMemberInClub(Club club, String memberName) {
        for (Member m : club.getMembers()) {
            if (m.getMemberName().equalsIgnoreCase(memberName)) return m;
        }
        return null;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ACCESSORS for Tries and Master Lists
    // ═══════════════════════════════════════════════════════════════════════════

    public List<Sport>  getAllSports()  { return sports;  }
    public List<Club>   getAllClubs()   { return clubs;   }
    public List<Member> getAllMembers() { return members; }
    public Trie         getNameTrie()   { return nameTrie; }
    public Trie         getIDTrie()     { return idTrie;   }
}
