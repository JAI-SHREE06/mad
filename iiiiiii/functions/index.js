const functions = require('firebase-functions');
const admin = require('firebase-admin');
admin.initializeApp();

/**
 * Triggered when a new missing person report is created.
 * Can be expanded to send push notifications to nearby users or run AI matching logic.
 */
exports.onNewMissingPerson = functions.firestore
    .document('missingPersons/{caseId}')
    .onCreate(async (snap, context) => {
        const newValue = snap.data();
        const caseId = context.params.caseId;

        console.log(`New missing person report: ${newValue.name} (ID: ${caseId})`);

        // Placeholder for future logic:
        // 1. Get location of the case
        // 2. Query nearby users from 'user_locations'
        // 3. Send FCM notifications

        return null;
    });

/**
 * Triggered when a potential match is identified.
 */
exports.onMatchDetected = functions.firestore
    .document('matches/{matchId}')
    .onCreate(async (snap, context) => {
        const matchData = snap.data();
        console.log(`Potential match detected with ${matchData.similarity}% similarity`);

        // Notify the reporter
        const reporterId = matchData.reportedBy;
        // Logic to send FCM...

        return null;
    });
