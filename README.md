# Android-Based Online Voting System

An Android-based online voting application developed using **Java, XML, and Firebase** during summer training. The application provides a digital voting workflow with OTP-based verification, voter validation, candidate selection, and result management.
<p align="center">
  <img src="https://github.com/user-attachments/assets/56670f55-37b0-44ae-9cb1-6594513e0f7d" width="200" alt="Home Screen" />
  <img src="https://github.com/user-attachments/assets/84f47864-d0eb-4438-b452-30d13c2ef4db" width="300" alt="System Architecture" />
  <img src="https://github.com/user-attachments/assets/f6e42030-fe9c-44a7-b155-56aa300adbef" width="200" alt="Registration Screen" />
</p>



## Project Overview

The Online Voting System aims to simplify the voting process through an Android application integrated with Firebase services.

Users can register, verify their identity through OTP authentication, log in, view available candidates, and cast their votes. An admin module provides functionality for election setup, vote management, and result publication.

## Key Features

- **Voter Registration:** Registration using name, email, Aadhaar details, Voter ID, and mobile number.
- **OTP Verification:** Phone-based OTP verification during registration and vote submission using Firebase Authentication.
- **Secure Login:** Email and password-based authentication.
- **Candidate Selection:** Candidate information fetched dynamically from Firebase Firestore.
- **One Vote Per User:** A `hasVoted` flag is maintained to prevent users from voting more than once.
- **Vote Management:** Vote counts are updated in Firestore using atomic operations.
- **Admin Module:** Supports election setup, vote resets, and result publication.
- **Results:** Displays election results using stored voting data.

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java |
| UI Development | XML, Material Design |
| IDE | Android Studio |
| Authentication | Firebase Authentication |
| Database | Firebase Cloud Firestore |
| OTP Verification | Firebase Phone Authentication |
| Cloud Platform | Google Firebase |

## System Architecture

The application follows a three-layer architecture:

1. **User Interface Layer:** Android application with XML layouts for user interaction.
2. **Application Logic:** Java-based implementation of registration, OTP verification, authentication, and voting logic.
3. **Backend Layer:** Firebase Authentication and Cloud Firestore for authentication and data storage.

## Database Structure

The Firestore database consists of the following collections:

| Collection | Purpose |
|---|---|
| Users | Stores registered voter information and voting status |
| Candidates | Stores candidate details and vote counts |
| Aadhar | Stores Aadhaar verification records |
| VoterId | Stores voter ID verification records |
| Admin | Stores admin-related information |

## Application Workflow

1. User registers by providing the required personal and voter details.
2. OTP verification is performed through the registered mobile number.
3. User logs in using email and password.
4. Available candidates are retrieved from Firestore.
5. User selects a candidate and confirms the vote.
6. A second OTP verification is performed before vote submission.
7. The vote count is updated and the user's `hasVoted` status is set to `true`.
8. Admin can manage election settings and publish results.

## Future Enhancements

- Biometric verification using ML Kit.
- Blockchain-based vote ledger for improved transparency.
- Integration with official government verification APIs.

## Setup and Installation

1. Clone this repository:

   ```bash
   git clone <repository-url>
   ```

2. Open the project in Android Studio.
3. Create and configure a Firebase project.
4. Enable the required Firebase Authentication methods and Cloud Firestore.
5. Add your Firebase configuration file (`google-services.json`) to the app module.
6. Configure the required Firestore collections and security rules.
7. Sync Gradle and run the application on an Android device or emulator.

## Disclaimer

This project was developed as a summer training project to explore Android application development, Firebase integration, OTP-based authentication, and cloud database management. It is an academic prototype and is not an officially certified election system.

