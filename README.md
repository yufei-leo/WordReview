# WordReview

WordReview is an Android vocabulary quiz for university students who want
to practise academic English and identify words that need more review.

## Features

- Complete a five-question quiz and get immediate feedback after each answer.
- Look up an online definition after submitting an answer.
- View total attempts, cumulative accuracy, and frequently missed words.
- Clear saved learning progress from Settings after confirming the action.

## How to run

1. Open the project in Android Studio and let Gradle sync.
2. Select an Android emulator or a compatible physical device.
3. Run the `app` configuration.

The quiz works offline. An internet connection is needed only to look up
an online definition.

## Architecture and privacy

WordReview uses Kotlin, Jetpack Compose, Material 3, and Navigation Compose.
A ViewModel handles learning progress through a repository and a Room DAO.

Room stores each word with its total attempts and correct answers. These
counts are enough to calculate accuracy and identify words for review.
When a learner requests a definition, the app sends the word to the
[Free Dictionary API](https://dictionaryapi.dev/). It does not send the
learner's answers or scores.

The Android backup rules exclude the local database directory from
cloud backup and Android device-to-device transfer. As a result, the
app does not provide automatic recovery of progress on a new device.

## Tests

- `QuizQuestionTest` checks correct and incorrect answer scoring.
- `PracticeScreenTest` checks navigation from the home screen and the
  feedback shown after submitting an answer.
- `WordProgressDaoTest` checks that Room combines repeated attempts for
  the same word using an in-memory database.

Run `QuizQuestionTest` locally. Run the other two tests on an emulator
or physical device.