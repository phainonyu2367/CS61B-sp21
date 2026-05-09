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
    /** The directory that stores all the branch-HEADS.**/
    public static final File BRANCHES = join(REFS, "branches");
    /** The directory that stage the files to be removed in the commit**/
    public static final File REMOVE = join(GITLET_DIR, "remove");


    public static void checkInit() {
        if (GITLET_DIR.exists()) {
            return;
        } else {
            message("Not in an initialized Gitlet directory.");
            System.exit(0);
        }
    }

    private static void exceptionBreak(String message) {
        System.out.println(message);
        System.exit(0);
    }

    private static Commit getCurrentCommit() {
        String commitSha1 = readContentsAsString(join(REFS, readContentsAsString(HEAD)));
        return getCommit(commitSha1);
    }

    private static Commit getCommit(String sha1Code) {
        File commit = join(COMMITS, sha1Code);
        if (commit.exists()) {
            return readObject(commit, Commit.class);
        } else {
            return null;
        }
    }

    /**
     * helper method that copy the files to the dir correspond to their sha1 code
     * @param dir directory, COMMITS or BLOBS
     * @param sha1Code sha1-code of the file
     * @param contents contents of the file, commit object or file-content
     */
    private static void cpFile(File dir, String sha1Code, Object... contents) {
        if (!dir.exists()) {
            dir.mkdir();
        }
        String beg = sha1Code.substring(0, 2), name = sha1Code.substring(2);
        File correDir = join(dir, beg);
        if (!correDir.exists()) {
            correDir.mkdir();
        }
        writeContents(join(correDir, name), contents);
    }

    private static File getBlob(String sha1code) {
        if (sha1code == null) {
            return null;
        }
        String beg = sha1code.substring(0, 2);
        String name = sha1code.substring(2);
        File blob = join(join(BLOBS, beg), name);
        if (blob.exists()) {
            return blob;
        } else {
            return null;
        }
    }

    public static void init() throws GitletException, IOException {
        if (GITLET_DIR.exists()) {
            exceptionBreak("A Gitlet version-control system already exists in the current directory.");
        } else {
            // initialize the .gitlet directory
            GITLET_DIR.mkdir();
            REFS.mkdir();
            HEAD.createNewFile();
            BRANCHES.mkdir();
            COMMITS.mkdir();
            File master = join(BRANCHES, "master");

            // create commit
            Commit initCommit;
            Date date = new Date(0);
            String msg = "Initial commit.";
            initCommit = new Commit(date, msg, null, null, null);

            // create hash value
            String commitSHA1 = sha1(initCommit);

            // update HEAD, master and commit
            writeContents(master, commitSHA1);
            writeContents(HEAD, "master");
            cpFile(COMMITS, commitSHA1, initCommit);
        }
    }

    public static void add(String fileName) throws GitletException, IOException {
        File file = join(CWD, fileName);
        if (!file.exists()) { // checks if the file exists
            exceptionBreak("File does not exist.");
        }
        if (!STAGING_AREA.exists()) {
            STAGING_AREA.mkdir();
        }

        if (REMOVE.exists()) {
            if(plainFilenamesIn(REMOVE).contains(fileName)) {
                restrictedDelete(join(REMOVE, fileName));
            }
        }

        File stagedFile = join(STAGING_AREA, fileName);
        Commit curCommit = getCurrentCommit();
        if (curCommit.haveSameFile(sha1(stagedFile))) {
            if (stagedFile.exists()) {
                restrictedDelete(stagedFile);
            }
        } else {
            writeContents(stagedFile, readContents(file));
        }
    }

    public static void commit(String msg) {
        List<String> remove = plainFilenamesIn(REMOVE);
        List<String> staged = plainFilenamesIn(STAGING_AREA);
        File currentBranch = join(REFS, readContentsAsString(HEAD));

        // Failure case handling
        if (msg == null) {
            exceptionBreak("Please enter a commit message.");
        }
        if (!STAGING_AREA.exists() || !REMOVE.exists() || remove.size() == 0 || staged.size() == 0) {
            exceptionBreak("No changes added to the commit.");
        }

        // Commit formation and save
        String parent = readContentsAsString(currentBranch);
        String commitSha1;
        Commit parentCommit = getCommit(parent);
        HashMap<String, String> blobs = new HashMap<>(parentCommit.getBlobs());
        File tmpFile;
        for (String file: remove) {
            blobs.remove(file);
            restrictedDelete(join(REMOVE, file));
        }
        for (String file: staged) {
            String hashcode = sha1(file);
            blobs.put(file, hashcode);
            tmpFile = join(STAGING_AREA, file);
            cpFile(BLOBS, hashcode, tmpFile);
            restrictedDelete(tmpFile);
        }
        Date date = new Date(0);
        Commit commit = new Commit(date, msg, parent, null, blobs);
        commitSha1 = sha1(commit);
        File file = join(COMMITS, commitSha1);
        writeObject(file, commit);

        // update refs
        writeContents(currentBranch, commitSha1);
    }

    public static void rm(String file) throws IOException {
        boolean changed = false;
        HashMap<String, String> blobs = getCurrentCommit().getBlobs();
        if (blobs.containsKey(file)) {
            writeContents(join(REMOVE, file), readContents(join(REMOVE, file)));
            restrictedDelete(join(CWD, file));
            changed = true;
        }
        File stagedFile = join(STAGING_AREA, file);
        if (stagedFile.exists()) {
            restrictedDelete(stagedFile);
            changed = true;
        }
        if (!changed) {
            exceptionBreak("No reason to remove the file.");
        }
    }

    private static String printCommitLog(String commitSha1) {
        Commit curCommit = getCommit(commitSha1);
        Formatter formatter = new Formatter(Locale.US);
        System.out.println("===");
        System.out.println("commit " + commitSha1);

        if (curCommit.isMergeCommit()) {
            String par1 = curCommit.getParent(0).substring(0, 7);
            String par2 = curCommit.getParent(1).substring(0, 7);
            System.out.println("Merge: " + par1 + " " + par2);
        }

        formatter.format("%1$ta %1$tb %1$td %1$tT %1$tY %1$tz", curCommit.getDate());
        System.out.println("Date: " + formatter);
        System.out.println(curCommit.getMessage());
        System.out.println();

        if (curCommit.isInitCommit()) {
            return null;
        } else {
            return curCommit.getParent(0);
        }
    }

    public static void log() {
        String commitSHA1 = readContentsAsString(join(REFS, readContentsAsString(HEAD)));
        while (true) {
            commitSHA1 = printCommitLog(commitSHA1);
            if (commitSHA1 == null) {
                return;
            }
        }
    }

    public static void globalLog() {
        List<String> commits = plainFilenamesIn(COMMITS);
        for (String commit: commits) {
            printCommitLog(commit);
        }
    }

    public static void find(String msg) {
        List<String> commits = plainFilenamesIn(COMMITS);
        Commit curCommit;
        boolean found = false;
        for (String commit: commits) {
            curCommit = getCommit(commit);
            if (curCommit.getMessage().equals(msg)) {
                message(commit);
                found = true;
            }
        }

        if (!found) {
            exceptionBreak("Found no commit with that message.");
        }
    }

    public static void status() {
        // print the branches
        List<String> branches = plainFilenamesIn(REFS);
        String currentBranch = readContentsAsString(HEAD);
        System.out.println("=== Branches ===");
        for (String branch: branches) {
            if (branch.equals(currentBranch)) {
                System.out.print('*');
            }
            System.out.println("branch");
        }
        System.out.println();

        // print the staged files
        List<String> stagedFiles = plainFilenamesIn(STAGING_AREA);
        System.out.println("=== Staged Files ===");
        for (String file: stagedFiles) {
            System.out.println(file);
        }
        System.out.println();

        // print the to-be-removed files
        List<String> removeFiles = plainFilenamesIn(REMOVE);
        System.out.println("=== Removed Files ===");
        for (String file: removeFiles) {
            System.out.println(file);
        }
        System.out.println();

        // print the unstaged modifications
        List<String> workingDirFiles = plainFilenamesIn(CWD);
        System.out.println("=== Modifications Not Staged For Commit ===");
        File workingFile, stagedFile;
        for (String file: stagedFiles) {
            if (workingDirFiles.contains(file)) {
                workingFile = join(CWD, file);
                stagedFile = join(STAGING_AREA, file);
                if (!sha1(workingFile).equals(sha1(stagedFile))) {
                    System.out.println(file + " (modified)");
                }
                workingDirFiles.remove(file);
            } else {
                System.out.println(file + " (modified)");
            }
        }

        // print the untracked files
        System.out.println("=== Untracked Files ===");
        for (String file: workingDirFiles) {
            if (!stagedFiles.contains(file) && !getCurrentCommit().getBlobs().containsKey(file)) {
                System.out.println(file);
            }
        }
    }

    private static boolean untrackedFilesExist() {
        List<String> workingDirFiles = plainFilenamesIn(CWD);
        Commit curCommit = getCurrentCommit();
        List<String> stagedFiles = plainFilenamesIn(STAGING_AREA);
        for (String file: workingDirFiles) {
            if (!curCommit.getBlobs().containsKey(file) && !stagedFiles.contains(file)) {
                return true;
            }
        }
        return true;
    }

    private static void checkoutCommit(String commitId) {
        if (untrackedFilesExist()) {
            exceptionBreak("There is an untracked file in the way; delete it, or add and commit it first.");
        }
        Commit commit = getCommit(commitId);
        if (commit == null) {
            exceptionBreak("No commit with that id exists.");
        }
        List<String> stagedFiles = plainFilenamesIn(STAGING_AREA);
        List<String> CWDFiles = plainFilenamesIn(CWD);
        for (String file: stagedFiles) { // clear the staging area
            restrictedDelete(join(STAGING_AREA, file));
        }

        if (commit.equals(getCurrentCommit())) {
            return;
        }

        for (String file: CWDFiles) { // clear the CWD
            restrictedDelete(join(CWD, file));
        }
        HashMap<String, String> blobs = commit.getBlobs();
        for (String file: blobs.keySet()) { // write all the files from the commit
            writeContents(join(CWD, file), readContents(getBlob(blobs.get(file))));
        }
    }

    private static void checkoutFile(Commit commit, String fileName) {
        File file = getBlob(commit.getBlob(fileName));
        if (file == null) {
            exceptionBreak("File does not exist in that commit.");
        } else {
            writeContents(join(CWD, fileName), readContents(file));
        }
    }

    public static void checkout(int mode, String[] args) {
        switch (mode) {
            case 1:
                if (readContentsAsString(HEAD).equals(args[1])) {
                    exceptionBreak("No need to checkout the current branch.");
                }
                File branch = join(REFS, args[1]);
                if (branch.exists()) {
                    checkoutCommit(readContentsAsString(branch));
                } else {
                    exceptionBreak("No such branch exists.");
                }
                break;
            case 2:
                checkoutFile(getCurrentCommit(), args[2]);
                break;
            case 3:
                // TODO: commit abbreviation.
                Commit commit = getCommit(args[1]);
                if (commit == null) {
                    exceptionBreak("No commit with that id exists.");
                } else {
                    checkoutFile(commit, args[3]);
                }
        }
    }

    public static void branch(String branchName) {
        File branch = join(REFS, branchName);
        if (branch.exists()) {
            exceptionBreak("A branch with that name already exists.");
        }
        writeContents(branch, readContentsAsString(join(REFS, readContentsAsString(HEAD))));
    }

    public static void rm_branch(String branchName) {
        if (readContentsAsString(HEAD).equals(branchName)) {
            exceptionBreak("Cannot remove the current branch.");
        }
        File branch = join(REFS, branchName);
        if (!branch.exists()) {
            exceptionBreak("A branch with that name does not exist.");
        }
        restrictedDelete(branch);
    }

    public static void reset(String commitId) {
        checkoutCommit(commitId);
    }

    public static void merge(String branchName) {

    }
}
