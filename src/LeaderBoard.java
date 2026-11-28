/**
 * The records of players who escaped, kept sorted by score (highest first)
 * and then by name, so that displaying them needs no sorting.
 */
public class LeaderBoard {
    private static class Record {
        private final String name;
        private final int score;

        Record(String name, int score) {
            this.name = name;
            this.score = score;
        }

        boolean ranksBefore(Record other) {
            if (score != other.score) {
                return score > other.score;
            }
            return name.compareTo(other.name) < 0;
        }
    }

    private final SimpleList<Record> records = new SimpleList<Record>();

    /**
     * Inserts a record at its sorted position in O(P) time. Equal records keep
     * their insertion order, and the same name may appear more than once.
     *
     * @param name  the player name
     * @param score the score of the player
     */
    public void add(String name, int score) {
        Record record = new Record(name, score);
        SimpleList.Cursor<Record> cursor = records.cursor();
        int position = 0;
        while (cursor.hasNext()) {
            if (record.ranksBefore(cursor.next())) {
                break;
            }
            position++;
        }
        records.add(position, record);
    }

    /**
     * Prints the leaderboard in O(P) time. Players with equal scores share the
     * same rank, and the next rank skips accordingly.
     */
    public void display() {
        System.out.println("Rank Name Score");
        SimpleList.Cursor<Record> cursor = records.cursor();
        int rank = 0;
        int position = 0;
        int previousScore = Integer.MIN_VALUE;
        while (cursor.hasNext()) {
            Record record = cursor.next();
            position++;
            if (record.score != previousScore) {
                rank = position;
            }
            System.out.println(rank + " " + record.name + " " + record.score);
            previousScore = record.score;
        }
    }
}
