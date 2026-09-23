# Atten Admin - Teacher's attendance app
Atten Admin is an Android app that lets teachers take class attendance in seconds. It works completely offline: no internet, server, account, Bluetooth or location is needed. All subjects and attendance records are stored on the phone.

## Features
* **Quick attendance:** everyone starts as present. Tap a roll number to mark the student absent, tap again to make them present.
* **Done and save:** a summary of present and absent students is shown before the session is saved.
* **Subjects:** add a subject with its name, standard/class, division and number of students. Roll numbers 1, 2, 3… are created automatically.
* **Optional session type:** pick Theory or Practical, or leave both unselected.
* **Batches:** split a class into 2 batches/groups for sessions.
* **Attendance percentage** for every student, with a graph.
* **Defaulter list:** students below a chosen limit (75% by default), ready to share.
* **History:** view, edit or delete past sessions.
* **Export:** save attendance as a CSV file.
* **Backup and restore:** save all data to a file and bring it back on any phone.

## Usage
1. Open the app and enter your name.
2. Tap **+** to add a subject.
3. Tap the start button next to the subject to take attendance.
4. Tap the students who are absent, then tap **Done** and **Save**.
5. Tap a subject's name to see attendance percentages and the defaulter list.

<!-- ### Screenshots
<img src="screenshots/1.png" width="200" height="375" alt="Screenshot 1"> <img src="screenshots/2.png" width="200" height="375" alt="Screenshot 2">
<img src="screenshots/3.png" width="200" height="375" alt="Screenshot 3"> <img src="screenshots/4.png" width="200" height="375" alt="Screenshot 4"> -->

## Building
Open the project in Android Studio, or build from the command line:

```
./gradlew assembleDebug
```

Requires JDK 17 or newer. Minimum Android version: 8.0 (API 26).

## Future Enhancements
* Student names next to roll numbers.
* Monthly attendance report.
