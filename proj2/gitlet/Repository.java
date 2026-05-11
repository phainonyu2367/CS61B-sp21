package gitlet;

import java.io.File;
import static gitlet.Utils.*;

// TODO: any imports you need here
import java.io.IOException;
import java.util.*;

/** Represents a gitlet repository.
 *  TODO: It's a good idea to give a description here of what else this Class
 *  does at a high level.
 *
 *  @author PhainonYU2367
 */
public class Repository {
    /**
     *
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
    /** Global-Commits */
    public static final File GLOBAL_COMMIT = join(GITLET_DIR, "global-commits");
    /** The directory that stores blobs.**/
    public static final File BLOBS = join(GITLET_DIR, "blobs");
    /** The directory that stores all HEADs.**/
    public static final File REFS = join(GITLET_DIR, "refs");
    /** The file that stores the HEAD.**/
    public final static File HEAD = join(GITLET_DIR, "HEAD"); // HEAD always points to the current branch's head
    /** The directory that stage the files to be removed in the commit**/
    public static final File REMOVE = join(GITLET_DIR, "remove");

    private static void breakWithException(String message) {
        System.out.println(message);
        System.exit(0);
    }

    public static void checkInit() {
        if (!GITLET_DIR.exists()) {
            breakWithException("Not in an initialized Gitlet directory.");
        }
    }

    /** Write the commit to the corresponding path to the commitId */
    private static void writeCommit(String commitId, Commit commit) throws IOException {
        String beg = commitId.substring(0, 2);
        String name = commitId.substring(2);
        File dir = join(COMMITS, beg);
        if (!dir.exists()) {
            dir.mkdir();
        }
        File commitFile = join(dir, name);
        commitFile.createNewFile();
        writeObject(commitFile, commit);
    }

    /** Read the commit according to the commitId, will not check whether commitId is correct or not.*/
    private static Commit readCommit(String commitId) {
        String beg = commitId.substring(0, 2);
        String name = commitId.substring(2);
        File commit = join(join(COMMITS, beg), name);
        return readObject(commit, Commit.class);
    }

    public static void init() throws IOException {
        if (GITLET_DIR.exists()) {
            breakWithException("A Gitlet version-control system already exists in the current directory.");
        }

        // Initialize the .gitlet directory files and subdirectories
        GITLET_DIR.mkdir();
        REFS.mkdir();
        COMMITS.mkdir();
        writeContents(HEAD, "master");
        File master = join(REFS, "master");

        // create the init commit
        Date date = new Date(0);
        String message = "initial commit";
        Commit initCommit = new Commit(date, message, null, null, null);
        String initCommitSha1 = initCommit.sha1();
        HashSet<String> commitSet = new HashSet<>();
        commitSet.add(initCommitSha1);

        // update and create init files
        writeContents(master, initCommitSha1);
        writeObject(GLOBAL_COMMIT, commitSet);
        writeCommit(initCommitSha1, initCommit);
    }

    public static void add(String fileName) throws GitletException, IOException {
    }

    public static void commit(String msg) {
    }

    public static void rm(String file) throws IOException {
    }

    private static String printCommitLog(String commitSha1) {
        return null;
    }

    public static void log() {
    }

    public static void globalLog() {
    }

    public static void find(String msg) {
    }

    public static void status() {
    }

    public static void checkout(int mode, String[] args) {
    }

    public static void branch(String branchName) {
    }

    public static void rm_branch(String branchName) {
    }

    public static void reset(String commitId) {
    }

    public static void merge(String branchName) {
    }
}
