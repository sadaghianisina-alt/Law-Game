LawGame: Trial Quest
====================

This project is made in Java. The GUI is built with Java Swing, styled to feel more like a polished desktop app.

The game follows one fictional court case: State v. Rivera. The player works through 10 stages of a trial while learning court topics such as consent searches, evidence, jury selection, objections, witness testimony, chain of custody, closing arguments, and burden of proof.

How to run
----------

Open this folder in VS Code:

C:\Users\sina\Downloads\LawGame

You need a JDK installed.

Commands:

javac *.java
java LawGame

Files
-----

- LawGame.java: Java Swing GUI, visual layout, and playable mini-games
- GameData.java: court-case stages, mini-game types, and achievements
- PlayerState.java: player name, score, stats, completed cases, and achievements
- SaveManager.java: save-slot system using text files
- saves folder: new save files are created here automatically
- save.txt: old legacy save file, still supported if it exists

Gameplay
--------

- 10 court-case stages
- Good-looking Java GUI with a lesson panel, stage prompt, score display, and buttons
- Main menu with New Save, Load Save, Delete Save, and Refresh Saves
- Each new save asks for a player name
- Auto-saves only after completing a stage
- No constant save prompts
- Each stage teaches a real courtroom topic

Save System
-----------

- New saves are separate .txt files in the saves folder.
- The player can create multiple save files.
- The player can delete old save files from the main menu.
- The game auto-saves to the currently loaded save file after each completed stage.
- The original save.txt file is still detected as a legacy save so old progress is not lost.

Playable mini-games
-------------------

- Evidence Runner: use arrow keys to collect exhibits and avoid rumor traps
- Evidence Sort: drag evidence cards into ADMIT or EXCLUDE zones
- Jury Selection: pick fair jurors and avoid biased jurors
- Objection Timing: quickly choose Hearsay, Relevance, Speculation, or No Objection
- Contradiction Spotter: click contradictions in a witness statement grid before time runs out

Achievements
------------

- Rights Defender
- Ethical Advocate
- Evidence Expert
- Courtroom Rookie
- Trial Champion
