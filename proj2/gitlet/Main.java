package gitlet;

import java.io.IOException;

/** Driver class for Gitlet, a subset of the Git version-control system.
 *  @author PhainonYU2367
 */
public class Main {

    private static void printIncorrectOperands(int expected, int actual) {
        Repository.checkInit();
        if (expected != actual) {
            System.out.println("Incorrect operands.");
            System.exit(0);
        }
    }

    /** Usage: java gitlet.Main ARGS, where ARGS contains
     *  <COMMAND> <OPERAND1> <OPERAND2> ... 
     */
    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                Utils.message("Please enter a command.");
                System.exit(0);
            }
            String firstArg = args[0];
            if (firstArg.equals("init")) {
                Repository.init();
            } else {
                switch(firstArg) {
                    case "add":
                        printIncorrectOperands(2, args.length);
                        Repository.add(args[1]);
                        break;
                    case "commit":
                        printIncorrectOperands(2, args.length);
                        Repository.commit(args[1], null);
                        break;
                    case "rm":
                        printIncorrectOperands(2, args.length);
                        Repository.rm(args[1]);
                        break;
                    case "log":
                        printIncorrectOperands(1, args.length);
                        Repository.log();
                        break;
                    case "global-log":
                        printIncorrectOperands(1, args.length);
                        Repository.globalLog();
                        break;
                    case "find":
                        printIncorrectOperands(2, args.length);
                        Repository.find(args[1]);
                        break;
                    case "status":
                        printIncorrectOperands(1, args.length);
                        Repository.status();
                        break;
                    case "checkout":
                        if (args.length < 2 || args.length > 4) {
                            System.out.println("Incorrect operands.");
                            System.exit(0);
                        }
                        if ((args.length == 3 && !args[1].equals("--")) || (args.length == 4 && !args[2].equals("--"))) {
                            System.out.println("Incorrect operands.");
                            System.exit(0);
                        }
                        Repository.checkout(args.length - 1, args);
                        break;
                    case "branch":
                        printIncorrectOperands(2, args.length);
                        Repository.branch(args[1]);
                        break;
                    case "rm-branch":
                        printIncorrectOperands(2, args.length);
                        Repository.rm_branch(args[1]);
                        break;
                    case "reset":
                        printIncorrectOperands(2, args.length);
                        Repository.reset(args[1]);
                        break;
                    case "merge":
                        printIncorrectOperands(2, args.length);
                        Repository.merge(args[1]);
                        break;
                    default:
                        Utils.message("No command with that name exists.");
                        System.exit(0);
                }
            }
        } catch (IOException excp) {
            throw new RuntimeException(excp);
        }
    }
}
