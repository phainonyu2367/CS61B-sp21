package gitlet;

import java.io.IOException;

/** Driver class for Gitlet, a subset of the Git version-control system.
 *  @author PhainonYU2367
 */
public class Main {

    /** Usage: java gitlet.Main ARGS, where ARGS contains
     *  <COMMAND> <OPERAND1> <OPERAND2> ... 
     */
    public static void main(String[] args) throws IOException {
        if (args == null) {
            Utils.message("Please enter a command.");
            System.exit(0);
        }
        String firstArg = args[0];
        if (firstArg == "init") {
            Repository.init();
        } else {
            Repository.checkInit();
            switch(firstArg) {
                case "add":
                    // TODO: handle the `add [filename]` command
                    break;
                // TODO: FILL THE REST IN
                default:
                    Utils.message("No command with that name exists.");
                    System.exit(0);
            }
        }
    }
}
