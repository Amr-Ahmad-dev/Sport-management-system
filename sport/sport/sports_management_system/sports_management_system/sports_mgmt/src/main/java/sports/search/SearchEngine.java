package sports.search;

import sports.entities.Club;
import sports.entities.Member;
import sports.entities.Sport;
import sports.trie.Trie;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
public class SearchEngine {

    public static Object trieSearchByName(Trie nameTrie, String name) {
        return nameTrie.search(name);
    }
    public static Object trieSearchByID(Trie idTrie, int id) {
        return idTrie.search(String.valueOf(id));
    }
    public static Sport linearSearchSport(List<Sport> allSports, String sportName) {
        for (Sport s : allSports) {
            if (s.getSportName().equalsIgnoreCase(sportName)) return s;
        }
        return null;
    }
    public static Club linearSearchClub(Sport parentSport, String clubName) {
        if (parentSport == null) return null;
        for (Club c : parentSport.getClubs()) {
            if (c.getClubName().equalsIgnoreCase(clubName)) return c;
        }
        return null;
    }

    public static Member linearSearchMember(List<Sport> allSports,
                                             String sportName,
                                             String clubName,
                                             String memberName) {
        Sport sport = linearSearchSport(allSports, sportName);
        if (sport == null) return null;

        Club club = linearSearchClub(sport, clubName);
        if (club == null) return null;

        for (Member m : club.getMembers()) {
            if (m.getMemberName().equalsIgnoreCase(memberName)) return m;
        }
        return null;
    }

    public static <T> List<T> binarySearch(List<T> sortedList,
                                            T target,
                                            Comparator<T> cmp,
                                            boolean printAll) {
        List<T> result = new ArrayList<>();

        if (sortedList == null || sortedList.isEmpty()) return result;

        if (printAll) {
            result.addAll(sortedList);
            return result;
        }

        int low  = 0;
        int high = sortedList.size() - 1;

        while (low <= high) {
            int mid    = low + (high - low) / 2;
            int cmpVal = cmp.compare(sortedList.get(mid), target);

            if (cmpVal == 0) {
                result.add(sortedList.get(mid));
                // Expand left for duplicates
                int left = mid - 1;
                while (left >= 0 && cmp.compare(sortedList.get(left), target) == 0) {
                    result.add(0, sortedList.get(left--));
                }
                // Expand right for duplicates
                int right = mid + 1;
                while (right < sortedList.size() && cmp.compare(sortedList.get(right), target) == 0) {
                    result.add(sortedList.get(right++));
                }
                return result;
            } else if (cmpVal < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return result;
    }



    public static List<Member> binarySearchMemberByName(List<Member> sortedList,
                                                         String name) {
        Member dummy = new Member(name, 0, null);
        return binarySearch(sortedList, dummy,
                sports.sorting.SortingAlgorithms.MEMBER_BY_NAME, false);
    }


    public static List<Club> binarySearchClubByName(List<Club> sortedList,
                                                     String name) {
        Club dummy = new Club(name, 0, null);
        return binarySearch(sortedList, dummy,
                sports.sorting.SortingAlgorithms.CLUB_BY_NAME, false);
    }


    public static List<Sport> binarySearchSportByName(List<Sport> sortedList,
                                                       String name) {
        Sport dummy = new Sport(name, 0f);
        return binarySearch(sortedList, dummy,
                sports.sorting.SortingAlgorithms.SPORT_BY_NAME, false);
    }
}
