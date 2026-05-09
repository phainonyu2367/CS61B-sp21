package gitlet;

import java.io.File;
import static gitlet.Utils.*;

// TODO: any imports you need here
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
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
    /** The directory that stores blobs.**/
    public static final File BLOBS = join(GITLET_DIR, "blobs");
    /** The directory that stores all HEADs.**/
    public static final File REFS = join(GITLET_DIR, "refs");
    /** The file that stores the HEAD.**/
    public final static File HEAD = join(GITLET_DIR, "HEAD"); // HEAD always points to the current branch's head
    /** The directory that stage the files to be removed in the commit**/
    public static final File REMOVE = join(GITLET_DIR, "remove");


    public static void checkInit() {
    }

    private static void exceptionBreak(String message) {
    }

    private static Commit getCurrentCommit() {
        return null;
    }

    private static Commit getCommit(String sha1Code) {
        return null;
    }

    /**
     * helper method that copy the files to the dir correspond to their sha1 code
     * @param dir directory, COMMITS or BLOBS
     * @param sha1Code sha1-code of the file
     * @param contents contents of the file, commit object or file-content
     */
    private static void cpFile(File dir, String sha1Code, File contents) {
    }

    private static File getBlob(String sha1code) {
        return null;
    }

    public static void init() throws GitletException, IOException {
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

    private static boolean untrackedFilesExist() {
        return false;
    }

    private static void checkoutCommit(String commitId) {
    }

    private static void checkoutFile(Commit commit, String fileName) {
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
