/**
 * The records of players who escaped, kept sorted by score (highest first)
 * and then by name.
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
     * Inserts a record at its sorted position. Equal records keep insertion order.
     *
     * @param name  the player name
     * @param score the number of moves remaining at the escape
     */
    public void add(String name, int score) {
        Record record = new Record(name, score);
        int position = 0;
        while (position < records.size() && !record.ranksBefore(records.get(position))) {
            position++;
        }
        records.add(position, record);
    }

    /**
     * Prints the leaderboard. Players with equal scores share the same rank.
     */
    public void display() {
        System.out.println("Rank Name Score");
        int rank = 0;
        int previousScore = Integer.MIN_VALUE;
        for (int i = 0; i < records.size(); i++) {
            Record record = records.get(i);
            if (record.score != previousScore) {
                rank = i + 1;
            }
            System.out.println(rank + " " + record.name + " " + record.score);
            previousScore = record.score;
        }
    }
}
