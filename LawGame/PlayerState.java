import java.util.ArrayList;

public class PlayerState {
    private String name;
    private int currentStage;
    private int score;
    private int ethicalChoices;
    private int evidenceWins;
    private int objectionsWon;
    private String saveFileName;
    private final ArrayList<String> completedCases;
    private final ArrayList<String> achievements;

    public PlayerState() {
        name = "New Player";
        currentStage = 0;
        score = 0;
        ethicalChoices = 0;
        evidenceWins = 0;
        objectionsWon = 0;
        saveFileName = "";
        completedCases = new ArrayList<String>();
        achievements = new ArrayList<String>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCurrentStage() {
        return currentStage;
    }

    public void setCurrentStage(int currentStage) {
        this.currentStage = currentStage;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int points) {
        score += points;
    }

    public int getEthicalChoices() {
        return ethicalChoices;
    }

    public void setEthicalChoices(int ethicalChoices) {
        this.ethicalChoices = ethicalChoices;
    }

    public void addEthicalChoice() {
        ethicalChoices++;
        if (ethicalChoices >= 3) {
            unlock(Achievement.ETHICAL_ADVOCATE);
        }
    }

    public int getEvidenceWins() {
        return evidenceWins;
    }

    public void setEvidenceWins(int evidenceWins) {
        this.evidenceWins = evidenceWins;
    }

    public void addEvidenceWin() {
        evidenceWins++;
        unlock(Achievement.EVIDENCE_EXPERT);
    }

    public int getObjectionsWon() {
        return objectionsWon;
    }

    public void setObjectionsWon(int objectionsWon) {
        this.objectionsWon = objectionsWon;
    }

    public String getSaveFileName() {
        return saveFileName;
    }

    public void setSaveFileName(String saveFileName) {
        this.saveFileName = saveFileName;
    }

    public void addObjectionWin() {
        objectionsWon++;
        unlock(Achievement.COURTROOM_ROOKIE);
    }

    public ArrayList<String> getCompletedCases() {
        return completedCases;
    }

    public ArrayList<String> getAchievements() {
        return achievements;
    }

    public void completeCase(String caseName) {
        if (!completedCases.contains(caseName)) {
            completedCases.add(caseName);
        }
    }

    public void addSavedCase(String caseName) {
        completeCase(caseName);
    }

    public void addSavedAchievement(String achievement) {
        if (!achievements.contains(achievement)) {
            achievements.add(achievement);
        }
    }

    public boolean unlock(Achievement achievement) {
        String title = achievement.getTitle();
        if (achievements.contains(title)) {
            return false;
        }

        achievements.add(title);
        return true;
    }
}
