import java.util.ArrayList;

enum MiniGameType {
    EVIDENCE_RUNNER,
    EVIDENCE_SORT,
    JURY_SELECTION,
    OBJECTION_TIMING,
    CONTRADICTION_SPOTTER
}

enum Achievement {
    RIGHTS_DEFENDER("Rights Defender"),
    ETHICAL_ADVOCATE("Ethical Advocate"),
    EVIDENCE_EXPERT("Evidence Expert"),
    COURTROOM_ROOKIE("Courtroom Rookie"),
    TRIAL_CHAMPION("Trial Champion");

    private final String title;

    Achievement(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}

class CaseStage {
    private final String title;
    private final String topic;
    private final String lesson;
    private final MiniGameType miniGameType;

    public CaseStage(String title, String topic, String lesson, MiniGameType miniGameType) {
        this.title = title;
        this.topic = topic;
        this.lesson = lesson;
        this.miniGameType = miniGameType;
    }

    public String getTitle() {
        return title;
    }

    public String getTopic() {
        return topic;
    }

    public String getLesson() {
        return lesson;
    }

    public MiniGameType getMiniGameType() {
        return miniGameType;
    }
}

class CaseBook {
    public static ArrayList<CaseStage> buildStages() {
        ArrayList<CaseStage> stages = new ArrayList<CaseStage>();

        stages.add(new CaseStage(
            "1. The Search",
            "Consent and the Fourth Amendment",
            "Case: State v. Rivera. Your client is accused of stealing a school laptop. The first fight is whether a backpack search was allowed. Refusing consent politely can protect rights without escalating the situation.",
            MiniGameType.EVIDENCE_RUNNER));
        stages.add(new CaseStage(
            "2. What Counts as Evidence?",
            "Relevant vs. unreliable evidence",
            "Courts care about proof that is reliable and connected to the case. In this stage, sort exhibits from rumors and guesses.",
            MiniGameType.EVIDENCE_SORT));
        stages.add(new CaseStage(
            "3. Choosing a Jury",
            "Bias and fair jurors",
            "A fair trial needs jurors who can listen before deciding. Remove clearly biased jurors and keep open-minded ones.",
            MiniGameType.JURY_SELECTION));
        stages.add(new CaseStage(
            "4. Opening Statements",
            "Opening is a roadmap",
            "Opening statements preview what the evidence will show. They should not insult, exaggerate, or promise facts that cannot be proven.",
            MiniGameType.OBJECTION_TIMING));
        stages.add(new CaseStage(
            "5. Direct Examination",
            "Witness testimony",
            "On direct examination, questions should help the witness explain what they personally saw, heard, or did.",
            MiniGameType.CONTRADICTION_SPOTTER));
        stages.add(new CaseStage(
            "6. Cross-Examination",
            "Testing credibility",
            "Cross-examination checks whether a witness is consistent. A contradiction matters most when it connects to an important fact.",
            MiniGameType.CONTRADICTION_SPOTTER));
        stages.add(new CaseStage(
            "7. Objections",
            "Evidence rules",
            "Objections ask the judge to enforce the rules. React quickly to hearsay, irrelevant questions, and speculation.",
            MiniGameType.OBJECTION_TIMING));
        stages.add(new CaseStage(
            "8. Chain of Custody",
            "Tracking exhibits",
            "Physical evidence needs a trustworthy history. If nobody can explain where an exhibit has been, the judge may not trust it.",
            MiniGameType.EVIDENCE_RUNNER));
        stages.add(new CaseStage(
            "9. Closing Argument",
            "Facts plus law",
            "Closing argument explains how the evidence proves the legal standard. It can persuade, but it must stay tied to facts.",
            MiniGameType.EVIDENCE_SORT));
        stages.add(new CaseStage(
            "10. Verdict",
            "Burden of proof",
            "The prosecution must prove the case beyond a reasonable doubt. Separate proof from suspicion before the final verdict.",
            MiniGameType.JURY_SELECTION));

        return stages;
    }
}
