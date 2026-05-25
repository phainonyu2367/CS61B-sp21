package gitlet;

import java.util.ArrayList;
import java.util.TreeMap;
import java.util.Map.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Formatter;
import java.util.Locale;

/** Represents a gitlet commit object.
 *  this represents the commit objects, it organizes the information of
 *  the commits and offer helpful methods for the Repository class to
 *  store and print log for the commits.
 *
 *  @author PhainonYU2367
 */
public class Commit implements Serializable {
    /** The timeStamp the commit was allocated*/
    private final Date date;

    /** The commitId of the parents, null if it don't have that parent*/
    private final ArrayList<String> parents;

    /** Map of the blobs' name and sha1 code in this commit*/
    private final TreeMap<String, String> blobs;

    /** The message of this Commit. */
    private final String message;

    /**
     * The util method that turns the information of the commit to unique sha1 code
     * @return unique sha1 code of the commit
     */
    public String sha1() {
        StringBuilder string = new StringBuilder();
        string.append(message).append(date.toString());
        if (parents != null) {
            for (String parent: parents) {
                string.append(parent);
            }
        }
        if (blobs != null) {
            for (String blob: blobs.values()) {
                string.append(blob);
            }
        }
        return Utils.sha1(string.toString());
    }

    /**
     * A method that will directly return formatted log string for log method in Repository class
     * @param commitId commitId of the commit
     * @return log the formatted result of the commit log
     */
    public String log(String commitId) {
        // Initializing the String Builder
        StringBuilder log = new StringBuilder();
        log.append("===\n");

        // Concatenating commitId
        log.append("commit ").append(commitId).append("\n");

        // check if this is a merge commit and add parents id
        if (parents.get(0) != null && parents.get(1) != null) {
            log.append("Merge: ");
            log.append(parents.get(0), 0, 7).append(" ");
            log.append(parents.get(1), 0, 7).append(" ");
            log.append("\n");
        }

        // Concatenating date
        Formatter formatter = new Formatter(Locale.US);
        formatter.format("%1$ta %1$tb %1$td %1$tT %1$tY %1$tz", date);
        log.append("Date: ").append(formatter).append("\n");

        // Concatenating message
        log.append(message).append("\n");
        log.append("\n");

        return log.toString();
    }

    public TreeMap<String, String> getBlobs() {
        if (blobs == null) {
            return new TreeMap<>();
        }
        return blobs;
    }

    public String getParent() {
        return parents.get(0);
    }

    public String getMergeParent() {
        return parents.get(1);
    }

    public String getMessage() {
        return message;
    }


    /**
     *
     * @param tStamp timestamp of the commit
     * @param msg message for the commit
     * @param p1 parent 1 of the commit
     * @param p2 parent 2 of the commit
     * @param b sha1 code of the files in the commit
     */
    Commit(Date tStamp, String msg, String p1, String p2, TreeMap<String, String> b) {
        date = tStamp;
        message = msg;
        parents = new ArrayList<>(2);
        parents.add(p1);
        parents.add(p2);
        blobs = b;
    }
}
