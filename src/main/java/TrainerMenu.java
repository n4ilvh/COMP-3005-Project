import java.util.Scanner;

public class TrainerMenu {
    private final Scanner scanner;
    private final TrainerService service = new TrainerService();
    private int trainerID;

    public TrainerMenu() {
        scanner = new Scanner(System.in);
        start();
    }

    /**
     * Allows the user to see the Trainer menu and input Trainer functions until they choose to exit.
     */
    public void start() {
        String tempID;
        //check if trainer is registered
        //if input is invalid, repeat prompt until it is valid
        do {

            tempID = input("To access the Trainer Menu, enter your Trainer ID (a positive integer above 0), or go back by typing '0': ");

            //exit if user enters command
            if (tempID.equals("0")) {
                exitMessage();
                return;
            }
            trainerID = service.trainerIsRegistered(tempID);

            switch (trainerID) {
                //if ID is valid but not registered
                case -1 -> System.out.println("ID is not registered.");
                //if ID is invalid
                case -2 -> System.out.println("ID must be a positive integer above 0.\nFor example, '1'.");
                //if exception was thrown
                case -3 -> System.out.println("An exception was thrown while checking if the ID was registered.");
            }

        } while (trainerID < 0);

        //if ID is registered, allow them to enter account with said ID
        System.out.println("""
                    ===== TRAINER ACCESS =====
                    1. Set Availability: Create distinct time windows when available for sessions or classes.
                    2. Schedule View: See your assigned PT sessions and classes.
                    3. Member Lookup: View a member's current goal and last metric.
                    0. Back: Return to main menu.""");
        while (true) {
            if (!scanner.hasNextLine()) { return; }

                switch (input("Enter a number from the menu (0 to 3): ")) {
                    case "1" -> setAvailability();
                    case "2" -> scheduleView();
                    case "3" -> memberLookup();
                    case "0" -> {
                        exitMessage();
                        return; }
                    default -> System.out.println("Invalid option.");
                }
        }
    }

    /**
     * Takes in a trainer's new availability time and adds it to the DBMS if appropriate, or explains why it can't be done.
     */
    public void setAvailability() {
        int availabilityID;
        String startString, endString;

        //try to get availability period from user and set it
        //if input is invalid, repeat prompt until it is valid or user exits
        do {

            System.out.println("Enter each timestamp in this format: yyyy-MM-dd HH:mm:ss. For example, '2026-12-02 14:30:00'." +
                    "\nGo back by typing '0': ");
            startString = input("Available period start time: ");
            endString = input("Available period end time: ");

            //exit if user enters command
            if (startString.equals("0") || endString.equals("0")) {
                return;
            }
            availabilityID = service.setAvailability(trainerID, startString, endString);

            switch (availabilityID) {
                //if timestamps were entered incorrectly
                case -1 -> System.out.println("Each timestamp must be entered in the format stated above.");
                //if availability has overlapping time
                case -2 -> System.out.println("Period given is overlapping with another group fitness class or PT session" +
                        "you currently have. Overlapping includes aligning with another class's/session's start or end time." +
                        "\nFor example, a start time of '2026-12-02 14:30:00' overlaps with a class's end time of '2026-12-02 14:30:00'.");
                //if exception was thrown
                case -3 -> System.out.println("An exception was thrown while checking if the ID was registered.");
            }

        } while (availabilityID < 0);

        System.out.println("Your new availability period has been set. Its availability ID is " + availabilityID + ".");
    }

    /**
     * Outputs schedule of PT sessions and group fitness classes of the trainer, or explains why it can't be done.
     */
    public void scheduleView() {
        String view, chooseExit;
        //try to output schedule of user
        //if exception occurs, repeat prompt until it is valid or user exits
        do {
            view = service.scheduleView(trainerID);
            //output full schedule, no schedule, or error message depending on TrainerService decision
            System.out.println(view.replace("Error", ""));

            chooseExit = input("Go back by typing '0', or try again by typing anything else: ");
            //exit if user enters command
            if (chooseExit.equals("0")) {
                return;
            }
        } while (view.contains("Error"));
    }

    /**
     * Outputs the latest health metric and fitness goal of a specified member, or explains why it can't be done.
     */
    public void memberLookup() {
        String firstName, lastName, lookup, chooseExit;
        //try to output schedule of user
        //if exception occurs, repeat prompt until it is valid or user exits
        do {

            System.out.println("Enter the member's name. Go back by typing '0': ");
            firstName = input("First name: ");
            lastName = input("Last name: ");

            //exit if user enters command
            if (firstName.equals("0") || lastName.equals("0")) {
                return;
            }

            lookup = service.memberLookup(firstName, lastName);
            //output full schedule, no schedule, or error message depending on TrainerService decision
            System.out.println(lookup.replace("Error", ""));

            chooseExit = input("Go back by typing '0', or try again by typing anything else: ");
            //exit if user enters command
            if (chooseExit.equals("0")) {
                return;
            }

        } while (lookup.contains("Error"));
    }

    /**
     * Outputs a prompt by the menu and takes input from the user.
     * @param prompt by menu
     * @return input from user
     */
    private String input(String prompt) {
        System.out.println(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Outputs a message when the user chooses to exit the Trainer menu.
     */
    private void exitMessage() {
        System.out.println("""
                        Returning to Main Menu ...
                        --------------------------
                        
                        """);
    }

}
