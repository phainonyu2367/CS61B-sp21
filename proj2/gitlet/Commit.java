package gitlet;

// TODO: any imports you need here
import java.util.ArrayList;
import java.util.TreeMap;
import java.util.Map.*;
import java.io.Serializable;
import java.util.Date; // TODO: You'll likely use this in this class
import java.util.Formatter;
import java.util.Locale;

/** Represents a gitlet commit object.
 *  TODO: It's a good idea to give a description here of what else this Class
 *  does at a high level.
 *
 *  @author PhainonYU2367
 */
public class Commit implements Serializable {
    /**
     * TODO: add instance variables here.
     *
     * List all instance variables of the Commit class here with a useful
     * comment above them describing what that variable represents and how that
     * variable is used. We've provided one example for `message`.
     */
    private Date date;

    private ArrayList<String> parents;

    private TreeMap<String, String> blobs;

    /** The message of this Commit. */
    private String message;

    /* TODO: fill in the rest of this class. */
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

    public String log(String commitId) {
        // Initializing the String Builder
        StringBuilder log = new StringBuilder();
        log.append("===\n");

        // Concatenating commitId
        log.append("commit ").append(commitId).append("\n");

        // check if this is a merge commit and add parents id
        if (parents.get(0) != null && parents.get(1) != null) {
            log.append("Merge: ");
            log.append(parents.get(0), 0, 6).append(" ");
            log.append(parents.get(1), 0, 6).append(" ");
            log.append("\n");
        }

        // Concatenating date

        log.append()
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
    }
}
