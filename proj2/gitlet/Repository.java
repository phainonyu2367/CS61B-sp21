package gitlet;

import java.io.File;
import static gitlet.Utils.*;

// TODO: any imports you need here
import java.io.IOException;
import java.util.Date;
import java.util.Formatter;
import java.util.Locale;
/** Represents a gitlet repository.
 *  TODO: It's a good idea to give a description here of what else this Class
 *  does at a high level.
 *
 *  @author PhainonYU2367
 */
public class Repository {
    /**
     * TODO: add instance variables here.
     *
     * List all instance variables of the Repository class here with a useful
     * comment above them describing what that variable represents and how that
     * variable is used. We've provided two examples for you.
     */

    /** The current working directory. */
    public static final File CWD = new File(System.getProperty("user.dir"));
    /** The .gitlet directory. */
    public static final File GITLET_DIR = join(CWD, ".gitlet");
    /** The staging area of .gitlet**/
    public static final File STAGING_AREA = join(GITLET_DIR, "staged");
    /** The directory that stores commits.**/
    public static final File COMMITS = join(GITLET_DIR, "commits");
    /** The directory that stores blobs.**/
    public static final File BLOBS = join(GITLET_DIR, "blobs");
    /** The directory that stores all HEADs.**/
    public static final File REFS = join(GITLET_DIR, "refs");
    /** The file that stores the HEAD.**/
    public static final File HEAD = join(GITLET_DIR, "HEAD");
    /** The directory that stores all the branch-HEADS.**/
    public static final File BRANCHES = join(REFS, "branches");


    public static void checkInit() {
        if (GITLET_DIR.exists()) {
            return;
        } else {
            message("Not in an initialized Gitlet directory.");
            System.exit(0);
        }
    }


    public static void init() throws IOException {
        if (GITLET_DIR.exists()) {
            message("A Gitlet version-control system already exists in the current directory.");
            System.exit(0);
        } else {
            // initialize the .gitlet directory
            GITLET_DIR.mkdir();
            REFS.mkdir();
            HEAD.createNewFile();
            BRANCHES.mkdir();
            COMMITS.mkdir();
            File master = join(BRANCHES, "master");

            Commit initCommit;
            Date date = new Date(0);
            String msg = "Initial commit.";
            initCommit = new Commit(date, msg, null, null, null);

            String commitSHA1 = Utils.sha1(initCommit);
            String beg = commitSHA1.substring(0, 2), file = commitSHA1.substring(2);
            File commitDir = join(COMMITS, beg);
            if (!commitDir.exists()) {
                commitDir.mkdir();
            }

            writeContents(HEAD, commitSHA1);
            writeContents(master, commitSHA1);
            writeObject(join(commitDir, file), initCommit);
        }
    }

    public void add(String file) {

    }

    public void commit(String msg) {

    }

    public void rm(String file) {

    }

    public void log() {

    }

    public void globalLog() {

    }

    public void find(String msg) {

    }

    public void status() {

    }

    public void checkout(int mode, String[] args) {

    }

    public void branch(String branchName) {

    }

    public void rm_branch(String branchName) {

    }

    public void reset(String commitId) {

    }

    public void merge(String branchName) {

    }
//import java.util.Date;
//import java.util.Formatter;
//import java.util.Locale;
//
//    public class test {
//        public static void main(String[] args) {
//            Date date = new Date(0);
//            Formatter formatter = new Formatter(Locale.US);
//            formatter.format("%1$ta %1$tb %1$td %1$tT %1$tY %1$tz", date);
//            System.out.println(formatter);
//        }
//    }
}
