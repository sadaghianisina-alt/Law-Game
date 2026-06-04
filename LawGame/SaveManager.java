import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class SaveManager {
    private static final String SAVE_FOLDER = "saves";
    private static final String LEGACY_SAVE_FILE = "save.txt";

    public static ArrayList<File> getSaveFiles() {
        ArrayList<File> files = new ArrayList<File>();
        File folder = new File(SAVE_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        File[] saveFiles = folder.listFiles();
        if (saveFiles != null) {
            for (File file : saveFiles) {
                if (file.isFile() && file.getName().toLowerCase().endsWith(".txt")) {
                    files.add(file);
                }
            }
        }

        File legacy = new File(LEGACY_SAVE_FILE);
        if (legacy.exists()) {
            files.add(legacy);
        }

        return files;
    }

    public static PlayerState createNewSave(String playerName) {
        PlayerState player = new PlayerState();
        player.setName(playerName);
        player.setSaveFileName(makeUniqueSavePath(playerName));
        save(player);
        return player;
    }

    public static PlayerState load(File file) {
        PlayerState player = new PlayerState();
        player.setSaveFileName(file.getPath());
        if (!file.exists()) {
            return player;
        }

        String section = "";
        try {
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.length() == 0) {
                    continue;
                }

                if (line.equals("[completedCases]") || line.equals("[achievements]")) {
                    section = line;
                } else if (section.equals("[completedCases]")) {
                    player.addSavedCase(line);
                } else if (section.equals("[achievements]")) {
                    player.addSavedAchievement(line);
                } else {
                    loadValue(player, line);
                }
            }
            scanner.close();
        } catch (FileNotFoundException exception) {
            return new PlayerState();
        }

        player.setSaveFileName(file.getPath());
        return player;
    }

    public static void save(PlayerState player) {
        if (player.getSaveFileName().length() == 0) {
            player.setSaveFileName(makeUniqueSavePath(player.getName()));
        }

        File file = new File(player.getSaveFileName());
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try {
            PrintWriter writer = new PrintWriter(file);
            writer.println("name=" + player.getName());
            writer.println("currentStage=" + player.getCurrentStage());
            writer.println("score=" + player.getScore());
            writer.println("ethicalChoices=" + player.getEthicalChoices());
            writer.println("evidenceWins=" + player.getEvidenceWins());
            writer.println("objectionsWon=" + player.getObjectionsWon());

            writer.println("[completedCases]");
            for (String caseName : player.getCompletedCases()) {
                writer.println(caseName);
            }

            writer.println("[achievements]");
            for (String achievement : player.getAchievements()) {
                writer.println(achievement);
            }

            writer.close();
        } catch (FileNotFoundException exception) {
            System.out.println("Could not save game.");
        }
    }

    public static boolean deleteSave(File file) {
        return file.exists() && file.delete();
    }

    public static String describeSave(File file) {
        PlayerState player = load(file);
        String fileLabel = file.getName();
        int stage = player.getCurrentStage() + 1;
        if (player.getCurrentStage() >= CaseBook.buildStages().size()) {
            stage = CaseBook.buildStages().size();
        }

        return player.getName() + " | Stage " + stage + "/10 | Score " + player.getScore() + " | " + fileLabel;
    }

    private static String makeUniqueSavePath(String playerName) {
        File folder = new File(SAVE_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String baseName = cleanFileName(playerName);
        File file = new File(folder, baseName + ".txt");
        int number = 2;
        while (file.exists()) {
            file = new File(folder, baseName + "_" + number + ".txt");
            number++;
        }

        return file.getPath();
    }

    private static String cleanFileName(String text) {
        String cleaned = text.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
        if (cleaned.length() == 0) {
            cleaned = "Player";
        }
        return cleaned;
    }

    private static void loadValue(PlayerState player, String line) {
        int equalsIndex = line.indexOf("=");
        if (equalsIndex == -1) {
            return;
        }

        String key = line.substring(0, equalsIndex);
        String value = line.substring(equalsIndex + 1);

        if (key.equals("name")) {
            player.setName(value);
        } else if (key.equals("currentStage") || key.equals("currentLevel")) {
            player.setCurrentStage(toInt(value));
        } else if (key.equals("score") || key.equals("totalScore")) {
            player.setScore(toInt(value));
        } else if (key.equals("ethicalChoices")) {
            player.setEthicalChoices(toInt(value));
        } else if (key.equals("evidenceWins")) {
            player.setEvidenceWins(toInt(value));
        } else if (key.equals("objectionsWon")) {
            player.setObjectionsWon(toInt(value));
        }
    }

    private static int toInt(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException exception) {
            return 0;
        }
    }
}
