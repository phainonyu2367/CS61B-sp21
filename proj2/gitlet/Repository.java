package gitlet;

import java.io.File;
import static gitlet.Utils.*;

import java.io.IOException;
import java.util.*;

/** Represents a gitlet repository.
 *  @author PhainonYU2367
 */
public class Repository {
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
    public final static File HEAD = join(GITLET_DIR, "HEAD");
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

    private static void writeBlob(File file) {
        String sha1Code = sha1(readContentsAsString(file));
        String beg = sha1Code.substring(0, 2);
        String name = sha1Code.substring(2);
        File dir = join(BLOBS, beg);
        File blob = join(dir, name);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        writeContents(blob, readContents(file));
    }

    private static File readBlob(String sha1Code) {
        String beg = sha1Code.substring(0, 2);
        String name = sha1Code.substring(2);
        return join(join(BLOBS, beg), name);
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

    /** Read the commit according to the commitId, will not check whether
     * commitId is correct or not.*/
    private static Commit readCommit(String commitId) {
        if (commitId.length() <= 2) {
            return null;
        }

        String beg = commitId.substring(0, 2);
        String name = commitId.substring(2);
        if (commitId.length() == 40) {
            File commit = join(join(COMMITS, beg), name);
            if (commit.exists()) {
                return readObject(commit, Commit.class);
            } else {
                return null;
            }
        } else {
            List<String> commits = plainFilenamesIn(join(COMMITS, beg));
            if (commits == null) {
                return null;
            } else {
                for (String commit: commits) {
                    if (commit.startsWith(name)) {
                        return readObject(join(join(COMMITS, beg), commit), Commit.class);
                    }
                }
            }
        }
        return null;
    }

    private static Commit getCurrentCommit() {
        String commitId = readContentsAsString(join(REFS, readContentsAsString(HEAD)));
        return readCommit(commitId);
    }

    public static void init() throws IOException {
        if (GITLET_DIR.exists()) {
            breakWithException("A Gitlet version-control system already exists " +
                    "in the current directory.");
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

    @SuppressWarnings("unchecked")
    public static void add(String fileName) throws IOException {
        // failure case check and initialization
        File file = join(CWD, fileName);
        if (!file.exists()) {
            breakWithException("File does not exist.");
        }
        if (!STAGING_AREA.exists()) {
            STAGING_AREA.mkdir();
        }

        // Check if is the same as in the current commit or not
        File stagedFile = join(STAGING_AREA, fileName);
        HashSet<String> removeFiles;
        if (!REMOVE.exists() || REMOVE.length() == 0) {
            removeFiles = new HashSet<>();
        } else {
            removeFiles = (HashSet<String>) readObject(REMOVE, HashSet.class);
        }
        Commit currentCommit = getCurrentCommit();
        TreeMap<String, String> blobs = currentCommit.getBlobs();
//        System.out.println(blobs.get(fileName).equals(sha1(readContents(file))));
        if (blobs != null && blobs.containsKey(fileName)
                && blobs.get(fileName).equals(sha1(readContents(file)))) {
            if (stagedFile.exists()) {
                stagedFile.delete();
            }
        } else {
            writeContents(stagedFile, readContents(file));
        }

        if (removeFiles != null && removeFiles.contains(fileName)) {
            removeFiles.remove(fileName);
            writeObject(REMOVE, removeFiles);
        }
    }

    @SuppressWarnings("unchecked")
    public static void commit(String msg, String mergeParent) throws IOException {
        // Failure cases checks
        List<String> stagedFiles = plainFilenamesIn(STAGING_AREA);
        if (stagedFiles == null) {
            stagedFiles = new ArrayList<>();
        }
        if (msg.isBlank()) {
            breakWithException("Please enter a commit message.");
        }
        HashSet<String> removeFiles;
        if (stagedFiles.isEmpty() && (!REMOVE.exists() || REMOVE.length() == 0)) {
            breakWithException("No changes added to the commit.");
        }

        // Update the blobs
        TreeMap<String, String> currentCommitBlobs = new TreeMap<>(getCurrentCommit().getBlobs());
        if (!REMOVE.exists() || REMOVE.length() == 0) {
            removeFiles = new HashSet<>();
        } else {
            removeFiles = (HashSet<String>) readObject(REMOVE, HashSet.class);
        }
        if (removeFiles != null) {
            for (String file: removeFiles) {
                currentCommitBlobs.remove(file);
            }
        }
        for (String file: stagedFiles) {
            writeBlob(join(STAGING_AREA, file));
            currentCommitBlobs.put(file, sha1(readContents(join(STAGING_AREA, file))));
        }

        // Instantiate the commit
        String parentId = readContentsAsString(join(REFS, readContentsAsString(HEAD)));
        Date date = new Date();
        Commit commit = new Commit(date, msg, parentId, mergeParent, currentCommitBlobs);

        // Update HEAD, COMMIT, and GLOBAL_COMMIT
        HashSet<String> commitSet = readObject(GLOBAL_COMMIT, HashSet.class);
        String commitId = commit.sha1();
        commitSet.add(commitId);
        writeObject(GLOBAL_COMMIT, commitSet);
        writeCommit(commitId, commit);
        writeContents(join(REFS, readContentsAsString(HEAD)), commitId);
        REMOVE.delete();

        // clear the staging area
        for (String file: stagedFiles) {
            join(STAGING_AREA, file).delete();
        }
    }

    @SuppressWarnings("unchecked")
    public static void rm(String file) {
        // Checks the failure cases
        File stagedFile = join(STAGING_AREA, file);
        TreeMap<String, String> currentCommitBlobs = getCurrentCommit().getBlobs();
        boolean inCurrentCommit = currentCommitBlobs != null
                && currentCommitBlobs.containsKey(file);
        if (!stagedFile.exists() && !inCurrentCommit) {
            breakWithException("No reason to remove the file.");
        }

        // update the staging area,
        // and checks the current commit to see if needed to update CWD and REMOVE
        if (stagedFile.exists()) {
            stagedFile.delete();
        }
        if (inCurrentCommit) {
            HashSet<String> removeFiles;
            if (!REMOVE.exists() || REMOVE.length() == 0) {
                removeFiles = new HashSet<>();
            } else {
                removeFiles = (HashSet<String>) readObject(REMOVE, HashSet.class);
            }
            removeFiles.add(file);
            writeObject(REMOVE, removeFiles);
            restrictedDelete(join(CWD, file));
        }
    }

    public static void log() {
        String currentCommitId = readContentsAsString(join(REFS, readContentsAsString(HEAD)));
        while (currentCommitId != null) {
            System.out.print(readCommit(currentCommitId).log(currentCommitId));
            currentCommitId = readCommit(currentCommitId).getParent();
        }
    }

    @SuppressWarnings("unchecked")
    public static void globalLog() {
        HashSet<String> globalCommit = readObject(GLOBAL_COMMIT, HashSet.class);
        if (globalCommit != null) {
            for (String commitId: globalCommit) {
                System.out.println(readCommit(commitId).log(commitId));
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static void find(String msg) {
        boolean found = false;
        HashSet<String> globalCommit = readObject(GLOBAL_COMMIT, HashSet.class);
        if (globalCommit != null) {
            for (String commitId: globalCommit) {
                if (readCommit(commitId).getMessage().equals(msg)) {
                    System.out.println(commitId);
                    found = true;
                }
            }
        }
        if (!found) {
            breakWithException("Found no commit with that message.");
        }
    }

    private static LinkedList<String> getUntrackedFiles() {
        LinkedList<String> untrackedFiles = new LinkedList<>();
        Commit currentCommit = getCurrentCommit();
        TreeMap<String, String> blobs = currentCommit.getBlobs();
        List<String> files = plainFilenamesIn(CWD);
        if (files != null) {
            for (String file: files) {
                if (!join(STAGING_AREA, file).exists()
                        && (blobs == null || !blobs.containsKey(file))) {
                    untrackedFiles.add(file);
                }
            }
        }
        return untrackedFiles;
    }

    private static void checkUntrackedFiles(TreeMap<String, String> targetBlobs) {
        TreeMap<String, String> currentBlobs = getCurrentCommit().getBlobs();
        List<String> files = plainFilenamesIn(CWD);
        if (files == null) {
            return;
        }
        for (String file: files) {
            boolean staged = join(STAGING_AREA, file).exists();
            boolean trackedNow = currentBlobs.containsKey(file);
            boolean trackedInTarget = targetBlobs.containsKey(file);
            if (!staged && !trackedNow && trackedInTarget) {
                breakWithException("There is an untracked file in the way; " +
                        "delete it, or add and commit it first.");
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static void status() {
        // print the branches
        System.out.println("=== Branches ===");
        List<String> branches = plainFilenamesIn(REFS);
        String currentBranch = readContentsAsString(HEAD);
        if (branches != null) {
            for (String branch : branches) {
                if (branch.equals(currentBranch)) {
                    System.out.println('*' + branch);
                } else {
                    System.out.println(branch);
                }
            }
        }
        System.out.println();

        // print the staged files
        System.out.println("=== Staged Files ===");
        List<String> stagedFiles = plainFilenamesIn(STAGING_AREA);
        if (stagedFiles != null) {
            for (String file: stagedFiles) {
                System.out.println(file);
            }
        }
        System.out.println();

        // print the removed files
        System.out.println("=== Removed Files ===");
        HashSet<String> removeFiles;
        if (!REMOVE.exists() || REMOVE.length() == 0) {
            removeFiles = new HashSet<>();
        } else {
            removeFiles = (HashSet<String>) readObject(REMOVE, HashSet.class);
        }
        for (String file: removeFiles) {
            System.out.println(file);
        }
        System.out.println();

        // print the modifications
        System.out.println("=== Modifications Not Staged For Commit ===");
        TreeMap<String, String> blobs = getCurrentCommit().getBlobs();
        List<String> files = plainFilenamesIn(CWD);
        if (files != null) {
            files = new ArrayList<>(files);
        }
        boolean staged = false;
        if (stagedFiles != null) {
            for (String file: stagedFiles) {
                if (join(CWD, file).exists()) {
                    if (!sha1(readContents(join(CWD, file)))
                            .equals(sha1(readContents(join(STAGING_AREA, file))))) {
                        System.out.println(file + "(modified)");
                    } else {
                        staged = true;
                    }
                    if (files != null) {
                        files.remove(file);
                    }
                } else {
                    System.out.println(file + "(deleted)");
                }
            }
        }
        if (!staged && blobs != null) {
            for (String file: blobs.keySet()) {
                if (join(CWD, file).exists()) {
                    if (!sha1(readContents(join(CWD, file)))
                            .equals(sha1(readContents(readBlob(blobs.get(file)))))) {
                        System.out.println(file + "(modified)");
                    }
                    if (files != null) {
                        files.remove(file);
                    }
                } else {
                    if (!removeFiles.contains(file)) {
                        System.out.println(file + "(deleted)");
                    }
                }
            }
        }
        System.out.println();

        // print the untracked files
        System.out.println("=== Untracked Files ===");
        LinkedList<String> untrackedFile = getUntrackedFiles();
        for (String file: untrackedFile) {
            System.out.println(file);
        }
        System.out.println();
    }

    private static boolean checkoutCommit(String commitId) {
        Commit commit = readCommit(commitId);
        if (commit == null) {
            return false;
        }

        // common failure case handling
        TreeMap<String, String> currentBlobs = getCurrentCommit().getBlobs();
        TreeMap<String, String> blobs = commit.getBlobs();
        checkUntrackedFiles(blobs);

        // CWD file update
        List<String> stagedFiles = plainFilenamesIn(STAGING_AREA);
        for (String blob: blobs.keySet()) {
            writeContents(join(CWD, blob), readContents(readBlob(blobs.get(blob))));
        }
        for (String blob: currentBlobs.keySet()) {
            if (!blobs.containsKey(blob)) {
                restrictedDelete(join(CWD, blob));
            }
        }

        // clean the staging area
        if (stagedFiles != null) {
            for (String file: stagedFiles) {
                join(STAGING_AREA, file).delete();
            }
        }
        return true;
    }

    public static void checkout(int mode, String[] args) {
        switch (mode) {
            case 1:
                String branch = args[1];
                if (branch.equals(readContentsAsString(HEAD))) {
                    breakWithException("No need to checkout the current branch.");
                }
                if (!join(REFS, branch).exists()) {
                    breakWithException("No such branch exists.");
                } else {
                    checkoutCommit(readContentsAsString(join(REFS, branch)));
                }
                writeContents(HEAD, branch);
                break;
            case 2:
                String file = args[2];
                TreeMap<String, String> blobs = getCurrentCommit().getBlobs();
                if (!blobs.containsKey(file)) {
                    breakWithException("File does not exist in that commit.");
                }
                writeContents(join(CWD, file), readContents(readBlob(blobs.get(file))));
                break;
            case 3:
                String commitId = args[1];
                file = args[3];
                Commit commit = readCommit(commitId);
                if (commit == null) {
                    breakWithException("No commit with that id exists.");
                }
                blobs = commit.getBlobs();
                if (!blobs.containsKey(file)) {
                    breakWithException("File does not exist in that commit. ");
                }
                writeContents(join(CWD, file), readContents(readBlob(blobs.get(file))));
        }

    }

    public static void branch(String branchName) {
        File branch = join(REFS, branchName);
        if (branch.exists()) {
            breakWithException("A branch with that name already exists.");
        }
        String currentCommitId =
                readContentsAsString(join(REFS, readContentsAsString(HEAD)));
        writeContents(branch, currentCommitId);
    }

    public static void rm_branch(String branchName) {
        File branch = join(REFS, branchName);
        if (!branch.exists()) {
            breakWithException("A branch with that name does not exist.");
        }
        if (branchName.equals(readContentsAsString(HEAD))) {
            breakWithException("Cannot remove the current branch.");
        }
        branch.delete();
    }

    public static void reset(String commitId) {
        Commit commitToReset = readCommit(commitId);
        if (commitToReset == null) {
            breakWithException("No commit with that id exists.");
        }

        // update CWD
        if (!checkoutCommit(commitId)) {
            breakWithException("No commit with that id exists.");
        }

        // update current branch
        String beg = commitId.substring(0, 2);
        String name = commitId.substring(2);
        File dir = join(COMMITS, beg);
        List<String> commits = plainFilenamesIn(dir);
        for (String commit: commits) {
            if (commit.substring(0, name.length()).equals(name)) {
                writeContents(join(REFS, readContentsAsString(HEAD)), beg + commit);
            }
        }
    }

    private static HashSet<String> getAllAncestors(String commitId) {
        HashSet<String> ancestors = new HashSet<>();
        LinkedList<String> fringe = new LinkedList<>();
        fringe.add(commitId);
        while (!fringe.isEmpty()) {
            String currentId = fringe.removeFirst();
            if (currentId == null || ancestors.contains(currentId)) {
                continue;
            }
            ancestors.add(currentId);
            Commit currentCommit = readCommit(currentId);
            fringe.add(currentCommit.getParent());
            fringe.add(currentCommit.getMergeParent());
        }
        return ancestors;
    }

    private static String findSplitPoint(String currentBranch, String targetBranch) {
        HashSet<String> currentBranchAncestors = getAllAncestors(currentBranch);
        LinkedList<String> fringe = new LinkedList<>();
        HashSet<String> visited = new HashSet<>();
        fringe.add(targetBranch);
        while (!fringe.isEmpty()) {
            String currentId = fringe.removeFirst();
            if (currentId == null || visited.contains(currentId)) {
                continue;
            }
            if (currentBranchAncestors.contains(currentId)) {
                return currentId;
            }
            visited.add(currentId);
            Commit currentCommit = readCommit(currentId);
            fringe.add(currentCommit.getParent());
            fringe.add(currentCommit.getMergeParent());
        }
        return null;
    }

    private static void conflictCreate(String name, File currentBlob, File targetBlob) {
        // update file in CWD
        File file = join(CWD, name);
        byte[] currentContents;
        byte[] targetContents;
        if (currentBlob == null) {
            currentContents = null;
        } else {
            currentContents = readContents(currentBlob);
        }
        if (targetBlob == null) {
            targetContents = null;
        } else {
            targetContents = readContents(targetBlob);
        }
        if (currentContents == null) {
            currentContents = new byte[0];
        }
        if (targetContents == null) {
            targetContents = new byte[0];
        }
        writeContents(file, "<<<<<<< HEAD\n", currentContents,
                "=======\n", targetContents, ">>>>>>>\n");
        // automatically stage the file
        File stagedFile = join(STAGING_AREA, name);
        writeContents(stagedFile, readContents(file));
    }


    @SuppressWarnings("unchecked")
    public static void merge(String branchName) throws IOException {
        boolean merged = false;
        // failure case handling
        List<String> stagedFiles = plainFilenamesIn(STAGING_AREA);
        HashSet<String> removeFiles;
        if (!REMOVE.exists() || REMOVE.length() == 0) {
            removeFiles = new HashSet<>();
        } else {
            removeFiles = (HashSet<String>) readObject(REMOVE, HashSet.class);
        }
        if (stagedFiles != null && !stagedFiles.isEmpty() || !removeFiles.isEmpty()) {
            breakWithException("You have uncommitted changes.");
        }
        File branch = join(REFS, branchName);
        if (!branch.exists()) {
            breakWithException("A branch with that name does not exist.");
        }
        if (branchName.equals(readContentsAsString(HEAD))) {
            breakWithException("Cannot merge a branch with itself.");
        }
        // get the split point of the branches' nodes
        String currentBranch = readContentsAsString(join(REFS, readContentsAsString(HEAD)));
        String targetBranch = readContentsAsString(join(REFS, branchName));
        Commit currentCommit = readCommit(currentBranch);
        Commit targetCommit = readCommit(targetBranch);
        String splitPointId = findSplitPoint(currentBranch, targetBranch);
        Commit splitPoint = readCommit(splitPointId);

        TreeMap<String, String> targetBlobsForCheck = targetCommit.getBlobs();
        checkUntrackedFiles(targetBlobsForCheck);

        if (splitPointId.equals(targetBranch)) {
            System.out.println("Given branch is an ancestor of the current branch.");
        } else if (splitPointId.equals(currentBranch)) {
            reset(targetBranch);
            System.out.println("Current branch fast-forwarded.");
        } else {
            TreeMap<String, String> splitBlobs = splitPoint.getBlobs();
            TreeMap<String, String> currentBlobs = currentCommit.getBlobs();
            TreeMap<String, String> targetBlobs = targetCommit.getBlobs();

            File tmp;
            String currentBlob, targetBlob, splitBlob;
            byte[] contents;
            for (String file : targetBlobs.keySet()) {
                if (!splitBlobs.containsKey(file)) { // the file is new in the target branch
                    if (!currentBlobs.containsKey(file)) { // removed in the current branch
                        tmp = join(CWD, file);
                        // add to CWD
                        contents = readContents(readBlob(targetBlobs.get(file)));
                        writeContents(tmp, contents);
                        // automatically stage
                        tmp = join(STAGING_AREA, file);
                        writeContents(tmp, contents);
                    } else { // added different contents in both branches
                        if (!currentBlobs.get(file).equals(targetBlobs.get(file))) {
                            currentBlob = currentBlobs.get(file);
                            targetBlob = targetBlobs.get(file);
                            conflictCreate(file, readBlob(currentBlob), readBlob(targetBlob));
                            merged = true;
                        }
                    }
                } else {
                    splitBlob = splitBlobs.remove(file);
                    // remove found files in split blob so we can know what is removed
                    currentBlob = currentBlobs.get(file);
                    targetBlob = targetBlobs.get(file);

                    // modified in the target branch (not considering remove)
                    if (!splitBlob.equals(targetBlob)) {
                        // not modified in current branch
                        if (splitBlob.equals(currentBlob)) {
                            contents = readContents(readBlob(targetBlob));
                            writeContents(join(CWD, file), contents);
                            writeContents(join(STAGING_AREA, file), contents);
                        } else {
                            // different modifies in the given branch and current branch
                            if (!targetBlob.equals(currentBlob)) {
                                if (currentBlob == null) {
                                    conflictCreate(file, null,
                                            readBlob(targetBlob));
                                    merged = true;
                                } else {
                                    conflictCreate(file, readBlob(currentBlob),
                                            readBlob(targetBlob));
                                    merged = true;
                                }
                            }
                        }
                    }
                }
            }

            // handle removed from target branch but not in current branch cases.
            for (String file : splitBlobs.keySet()) {
                splitBlob = splitBlobs.get(file);
                currentBlob = currentBlobs.get(file);
                if (!targetBlobs.containsKey(file)) {
                    if (currentBlob == null) {
                        continue;
                    } else if (splitBlob.equals(currentBlob)) {
                        rm(file);
                    } else {
                        conflictCreate(file, readBlob(currentBlob), null);
                        merged = true;
                    }
                }
            }

            commit("Merged " + branchName + " into "
                    + readContentsAsString(HEAD) + ".",
                    readContentsAsString(join(REFS, branchName)));
            if (merged) {
                System.out.println("Encountered a merge conflict.");
            }
        }
    }
}
