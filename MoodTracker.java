import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

// A custom exception to handle invalid mood entries
class InvalidMoodException extends Exception {
    public InvalidMoodException() {
        super("The mood is not valid.");
    }
}

public class MoodTracker {

    private ArrayList<Mood> moods;

    public MoodTracker() {
        this.moods = new ArrayList<>();
    }

    private boolean isMoodValid(Mood mood) {
        for (Mood tempMood : this.moods) {
            if (tempMood.equals(mood)) {
                return false;
            }
        }
        return true;
    }

    public void addMood(Scanner scanner) {
        System.out.println("Enter the mood name");
        String moodName = scanner.nextLine();

        System.out.println("Are you tracking the mood for a current day? y/n");
        String isForCurrentDate = scanner.nextLine();
        Mood moodToAdd = null;

        if (isForCurrentDate.equalsIgnoreCase("n")) {
            try {
                System.out.println("Input the date in MM/dd/yyyy format:");
                String moodDateStr = scanner.nextLine();
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
                LocalDate moodDate = LocalDate.parse(moodDateStr, dateFormatter);
                System.out.println("Input the time in HH:mm:ss format:");
                String moodTimeStr = scanner.nextLine();
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                LocalTime moodTime = LocalTime.parse(moodTimeStr, timeFormatter);
                System.out.println("Add notes about this mood");
                String moodNotes = scanner.nextLine();

                if (moodNotes.strip().equalsIgnoreCase("")) {
                    moodToAdd = new Mood(moodName, moodDate, moodTime);
                } else {
                    moodToAdd = new Mood(moodName, moodDate, moodTime, moodNotes);
                }
            } catch (DateTimeParseException dfe) {
                System.out.println("Incorrect format of date or time. Cannot create mood.\n" + dfe);
                return;
            }
        } else {
            System.out.println("Add notes about this mood");
            String moodNotes = scanner.nextLine();
            if (moodNotes.strip().equalsIgnoreCase("")) {
                moodToAdd = new Mood(moodName);
            } else {
                moodToAdd = new Mood(moodName, moodNotes);
            }
        }

        if (moodToAdd != null) {
            if (isMoodValid(moodToAdd)) {
                this.moods.add(moodToAdd);
                System.out.println("The mood has been added to the tracker");
            } else {
                System.out.println("The mood is not valid because it already exists.");
            }
        }
    }

    public boolean deleteMoods(LocalDate moodDate) {
        return this.moods.removeIf(mood -> mood.getDate().equals(moodDate));
    }
    
    public boolean deleteMood(Mood mood) {
        return this.moods.remove(mood);
    }
    
    public void handleDeleteMoods(Scanner scanner) {
        System.out.println("Enter '1' to delete all moods by date\n" +
                           "Enter '2' to delete a specific mood");
        String deleteVariant = scanner.nextLine();
        
        if (deleteVariant.equals("1")) {
            try {
                System.out.println("Input the date in MM/dd/yyyy format:");
                String moodDateStr = scanner.nextLine();
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
                LocalDate moodDate = LocalDate.parse(moodDateStr, dateFormatter);
                boolean areMoodsDeleted = this.deleteMoods(moodDate);
                if (areMoodsDeleted) {
                    System.out.println("The moods have been deleted.");
                } else {
                    System.out.println("No matching moods found.");
                }
            } catch (DateTimeParseException dfe) {
                System.out.println("Incorrect format of date. Cannot delete mood.");
            }
        } else if (deleteVariant.equals("2")) {
            try {
                System.out.println("Enter the mood name");
                String moodName = scanner.nextLine();
                System.out.println("Input the date in MM/dd/yyyy format:");
                String moodDateStr = scanner.nextLine();
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
                LocalDate moodDate = LocalDate.parse(moodDateStr, dateFormatter);
                System.out.println("Input the time in HH:mm:ss format:");
                String moodTimeStr = scanner.nextLine();
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                LocalTime moodTime = LocalTime.parse(moodTimeStr, timeFormatter);
                Mood delMood = new Mood(moodName, moodDate, moodTime);
                boolean isMoodDeleted = this.deleteMood(delMood);
                if (isMoodDeleted) {
                    System.out.println("The mood has been deleted.");
                } else {
                    System.out.println("No matching mood found.");
                }
            } catch (DateTimeParseException dfe) {
                System.out.println("Incorrect format of date or time. Cannot delete mood.");
            }
        }
    }

    public void handleEditMoods(Scanner scanner) {
        try {
            System.out.println("Enter the mood name to edit:");
            String moodName = scanner.nextLine();
            System.out.println("Input the date of the mood in MM/dd/yyyy format:");
            String moodDateStr = scanner.nextLine();
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
            LocalDate moodDate = LocalDate.parse(moodDateStr, dateFormatter);
            System.out.println("Input the time of the mood in HH:mm:ss format:");
            String moodTimeStr = scanner.nextLine();
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            LocalTime moodTime = LocalTime.parse(moodTimeStr, timeFormatter);
            
            Mood moodToUpdate = null;
            for (Mood mood : this.moods) {
                if (mood.getName().equalsIgnoreCase(moodName) && 
                    mood.getDate().isEqual(moodDate) && 
                    mood.getTime().equals(moodTime)) {
                    
                    moodToUpdate = mood;
                    break;
                }
            }
            
            if (moodToUpdate != null) {
                System.out.println("Add new notes for this mood:");
                String newNotes = scanner.nextLine();
                moodToUpdate.setNotes(newNotes);
                System.out.println("The mood has been successfully edited.");
            } else {
                System.out.println("No matching mood could be found.");
            }
            
        } catch (DateTimeParseException dfe) {
            System.out.println("Incorrect format of date or time. Cannot edit mood.");
        }
    }
    
    public void searchMoods(LocalDate moodDate) {
        boolean found = false;
        System.out.println("Moods on " + moodDate + ":");
        for (Mood tempMood : this.moods) {
            if (tempMood.getDate().equals(moodDate)) {
                found = true;
                System.out.println(tempMood);
            }
        }
        if (!found) {
            System.out.println("No matching records could be found!");
        }
    }

    public void searchMood(Mood moodToFind) {
        boolean found = false;
        for (Mood tempMood : this.moods) {
            if (tempMood.equals(moodToFind)) {
                found = true;
                System.out.println("Found matching mood:");
                System.out.println(tempMood);
            }
        }
        if (!found) {
            System.out.println("No matching record could be found!");
        }
    }
    
    public void handleSearchMoods(Scanner scanner) {
        System.out.println("Enter '1' to search for all moods by date\n" +
                           "Enter '2' to search for a specific mood");
        String searchVariant = scanner.nextLine();

        if (searchVariant.equals("1")) {
            try {
                System.out.println("Input the date in MM/dd/yyyy format:");
                String moodDateStr = scanner.nextLine();
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
                LocalDate moodDate = LocalDate.parse(moodDateStr, dateFormatter);
                this.searchMoods(moodDate);
            } catch (DateTimeParseException dfe) {
                System.out.println("Incorrect format of date. Cannot search mood.");
            }
        } else if (searchVariant.equals("2")) {
            try {
                System.out.println("Enter the mood name");
                String moodName = scanner.nextLine();
                System.out.println("Input the date in MM/dd/yyyy format:");
                String moodDateStr = scanner.nextLine();
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
                LocalDate moodDate = LocalDate.parse(moodDateStr, dateFormatter);
                System.out.println("Input the time in HH:mm:ss format:");
                String moodTimeStr = scanner.nextLine();
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                LocalTime moodTime = LocalTime.parse(moodTimeStr, timeFormatter);
                Mood moodToFind = new Mood(moodName, moodDate, moodTime);
                this.searchMood(moodToFind);
            } catch (DateTimeParseException dfe) {
                System.out.println("Incorrect format of date or time. Cannot search mood.");
            }
        } else {
            System.out.println("Not a valid input!");
        }
    }

    // Corrected method, no longer needs a Scanner
    public void handleGetAllMoods() {
        if (this.moods.isEmpty()) {
            System.out.println("No moods have been added yet.");
            return;
        }

        System.out.println("--- All Tracked Moods ---");
        for (Mood moodObj : this.moods) {
            System.out.println(moodObj);
        }
        System.out.println("-------------------------");
    }

    public static void main(String[] args) {
        MoodTracker myMoodTracker = new MoodTracker();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("Press 'a' to add mood\n" +
                               "'d' to delete mood(s)\n" +
                               "'e' to edit mood\n" +
                               "'s' to search for moods\n" +
                               "'M' to get all moods\n" +
                               "'w' to write the moods to a file\n" +
                               "Type 'Exit' to exit");
            
            String menuOption = scanner.nextLine();
            
            switch (menuOption) {
                case "a":
                    myMoodTracker.addMood(scanner);
                    break;
                case "d":
                    myMoodTracker.handleDeleteMoods(scanner);
                    break;
                case "e":
                    myMoodTracker.handleEditMoods(scanner);
                    break;
                case "s":
                    myMoodTracker.handleSearchMoods(scanner);
                    break;
                case "M":
                    myMoodTracker.handleGetAllMoods();
                    break;
                case "Exit":
                    System.out.println("Thank you for using the MoodTracker. Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Not a valid input!");
                    break;
            }
        }
    }
}