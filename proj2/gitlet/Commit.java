package gitlet;

// TODO: any imports you need here
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map.*;
import java.io.Serializable;
import java.util.Date; // TODO: You'll likely use this in this class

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
    private Date timeStamp;

    private ArrayList<String> parents;

    private HashMap<String, String> blobs;

    /** The message of this Commit. */
    private String message;

    /* TODO: fill in the rest of this class. */
    public boolean haveSameFile(String hashcode) {
        return blobs.containsKey(hashcode);
    }

    public HashMap<String, String> getBlobs() {
        return blobs;
    }

    public String getBlob(String fileName) {
        return blobs.getOrDefault(fileName, null);
    }

    public boolean isMergeCommit() {
        return parents.size() == 2;
    }

    public boolean isInitCommit() {
        return parents.isEmpty();
    }

    public String getParent(int i) {
        assert i < parents.size() && i >= 0;
        return parents.get(i);
    }

    public Date getDate() {
        return timeStamp;
    }

    public String getMessage() {
        return message;
    }

    public ArrayList<String> getParents() {
        return parents;
    }


    /**
     *
     * @param tStamp timestamp of the commit
     * @param msg message for the commit
     * @param p1 parent 1 of the commit
     * @param p2 parent 2 of the commit
     * @param b sha1 code of the files in the commit
     */
    Commit(Date tStamp, String msg, String p1, String p2, HashMap<String, String> b) {
        timeStamp = tStamp;
        message = msg;
        parents = new ArrayList<String>();
        if (p1 != null) {
            parents.add(p1);
            if (p2 != null) {
                parents.add(p2);
            }
        }
        blobs = b;
    }
}
