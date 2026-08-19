package com.example.data.demo

import com.example.data.model.AppNotification
import com.example.data.model.CaseStatus
import com.example.data.model.CaseUpdate
import com.example.data.model.MatchLevel
import com.example.data.model.MissingPerson
import com.example.data.model.PotentialMatch
import com.example.data.model.Sighting

object DemoDataSeeder {

    fun getSampleMissingPersons(): List<MissingPerson> {
        val now = System.currentTimeMillis()
        val oneDay = 86400000L

        return listOf(
            MissingPerson(
                id = "case_aarav_001",
                name = "Aarav Kumar",
                age = 14,
                gender = "Male",
                description = "Wearing a navy blue school uniform shirt and khaki trousers. Has a small scar near left eyebrow.",
                lastKnownLocation = "T. Nagar, Chennai, Tamil Nadu",
                latitude = 13.0418,
                longitude = 80.2341,
                dateLastSeen = "15 Aug 2026",
                contactNumber = "+91 98401 23456",
                imageUrl = "https://images.unsplash.com/photo-1544717305-2782549b5136?w=600&auto=format&fit=crop&q=80",
                faceEmbedding = listOf(
                    0.25f, 0.35f, 0.05f, -0.02f, 0.40f, 0.90f, 0.88f, 0.20f,
                    0.65f, 0.68f, 0.62f, 0.58f, 0.55f, 0.60f, 0.64f, 0.59f,
                    0.50f, 0.52f, 0.48f, 0.45f, 0.42f, 0.40f, 0.41f, 0.39f,
                    0.72f, 0.65f, 0.55f, 0.08f, 0.07f, 0.10f, 0.60f, 1.0f
                ),
                status = CaseStatus.REPORTED,
                reportedBy = "demo_parent_1",
                reporterName = "Ramesh Kumar (Father)",
                createdAt = now - (oneDay * 3),
                updatedAt = now - (oneDay * 3)
            ),
            MissingPerson(
                id = "case_ananya_002",
                name = "Ananya Sharma",
                age = 16,
                gender = "Female",
                description = "Last seen wearing a maroon kurti and black jeans, carrying a beige college backpack.",
                lastKnownLocation = "Indiranagar, Bengaluru, Karnataka",
                latitude = 12.9784,
                longitude = 77.6408,
                dateLastSeen = "12 Aug 2026",
                contactNumber = "+91 98802 34567",
                imageUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=600&auto=format&fit=crop&q=80",
                faceEmbedding = listOf(
                    0.28f, 0.38f, -0.03f, 0.01f, 0.60f, 0.92f, 0.94f, 0.22f,
                    0.70f, 0.72f, 0.68f, 0.65f, 0.60f, 0.62f, 0.66f, 0.63f,
                    0.54f, 0.56f, 0.52f, 0.49f, 0.45f, 0.44f, 0.43f, 0.42f,
                    0.75f, 0.68f, 0.60f, 0.10f, 0.07f, 0.08f, 0.62f, 1.0f
                ),
                status = CaseStatus.UNDER_INVESTIGATION,
                reportedBy = "demo_parent_2",
                reporterName = "Sunita Sharma (Mother)",
                createdAt = now - (oneDay * 6),
                updatedAt = now - (oneDay * 1)
            ),
            MissingPerson(
                id = "case_rahul_003",
                name = "Rahul Raj",
                age = 28,
                gender = "Male",
                description = "Height 5'10\", slim build, wearing black round spectacles and grey hoodie. Software engineer.",
                lastKnownLocation = "Hitech City, Hyderabad, Telangana",
                latitude = 17.4435,
                longitude = 78.3772,
                dateLastSeen = "10 Aug 2026",
                contactNumber = "+91 99490 45678",
                imageUrl = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=600&auto=format&fit=crop&q=80",
                faceEmbedding = listOf(
                    0.30f, 0.40f, 0.02f, 0.00f, 0.30f, 0.85f, 0.86f, 0.24f,
                    0.58f, 0.60f, 0.55f, 0.52f, 0.48f, 0.50f, 0.53f, 0.51f,
                    0.44f, 0.46f, 0.42f, 0.40f, 0.38f, 0.37f, 0.36f, 0.35f,
                    0.65f, 0.58f, 0.50f, 0.12f, 0.07f, 0.08f, 0.65f, 1.0f
                ),
                status = CaseStatus.POTENTIAL_MATCH,
                reportedBy = "demo_family_3",
                reporterName = "Vikram Raj (Brother)",
                createdAt = now - (oneDay * 8),
                updatedAt = now - (oneDay * 2)
            ),
            MissingPerson(
                id = "case_priya_004",
                name = "Priya Patel",
                age = 8,
                gender = "Female",
                description = "Missing from municipal playground. Wearing yellow floral frock and pink sandals.",
                lastKnownLocation = "Marina Beach Promenade, Chennai, Tamil Nadu",
                latitude = 13.0499,
                longitude = 80.2824,
                dateLastSeen = "16 Aug 2026",
                contactNumber = "+91 97910 88990",
                imageUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=600&auto=format&fit=crop&q=80",
                faceEmbedding = listOf(
                    0.22f, 0.30f, 0.01f, 0.04f, 0.70f, 0.95f, 0.95f, 0.18f,
                    0.75f, 0.78f, 0.74f, 0.70f, 0.65f, 0.68f, 0.70f, 0.67f,
                    0.58f, 0.60f, 0.56f, 0.52f, 0.49f, 0.48f, 0.47f, 0.46f,
                    0.80f, 0.72f, 0.65f, 0.06f, 0.08f, 0.07f, 0.58f, 1.0f
                ),
                status = CaseStatus.REPORTED,
                reportedBy = "demo_parent_4",
                reporterName = "Deepak Patel (Father)",
                createdAt = now - (oneDay * 2),
                updatedAt = now - (oneDay * 2)
            ),
            MissingPerson(
                id = "case_kiran_005",
                name = "Kiran Varma",
                age = 21,
                gender = "Male",
                description = "Wearing blue polo t-shirt and grey sneakers. Last seen near Central Railway Terminal.",
                lastKnownLocation = "Central Station, Chennai, Tamil Nadu",
                latitude = 13.0827,
                longitude = 80.2755,
                dateLastSeen = "05 Aug 2026",
                contactNumber = "+91 98412 11223",
                imageUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=600&auto=format&fit=crop&q=80",
                faceEmbedding = listOf(
                    0.26f, 0.36f, 0.00f, 0.00f, 0.45f, 0.88f, 0.89f, 0.21f,
                    0.62f, 0.64f, 0.60f, 0.56f, 0.52f, 0.54f, 0.58f, 0.55f,
                    0.48f, 0.50f, 0.46f, 0.44f, 0.40f, 0.39f, 0.38f, 0.37f,
                    0.68f, 0.62f, 0.52f, 0.09f, 0.06f, 0.10f, 0.61f, 1.0f
                ),
                status = CaseStatus.RESOLVED,
                reportedBy = "demo_parent_5",
                reporterName = "Ravi Varma (Father)",
                createdAt = now - (oneDay * 15),
                updatedAt = now - (oneDay * 4)
            )
        )
    }

    fun getSampleSightings(): List<Sighting> {
        val now = System.currentTimeMillis()
        val oneDay = 86400000L

        return listOf(
            Sighting(
                id = "sight_001",
                missingPersonId = "case_rahul_003",
                imageUrl = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=600&auto=format&fit=crop&q=80",
                description = "Spotted a young man matching description sitting near food court at Inorbit Mall.",
                latitude = 17.4359,
                longitude = 78.3826,
                locationName = "Inorbit Mall, Madhapur, Hyderabad",
                date = "16 Aug 2026",
                time = "18:45",
                reportedBy = "community_volunteer_1",
                reporterContact = "+91 98490 00112",
                createdAt = now - (oneDay * 2),
                similarityScore = 92,
                status = "MATCH_CONFIRMED"
            ),
            Sighting(
                id = "sight_002",
                missingPersonId = "case_ananya_002",
                imageUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=600&auto=format&fit=crop&q=80",
                description = "Saw a girl asking for directions near Metro station ticket counter.",
                latitude = 12.9756,
                longitude = 77.6050,
                locationName = "MG Road Metro, Bengaluru",
                date = "15 Aug 2026",
                time = "14:20",
                reportedBy = "community_volunteer_2",
                reporterContact = "+91 98800 22334",
                createdAt = now - (oneDay * 3),
                similarityScore = 87,
                status = "UNDER_REVIEW"
            ),
            Sighting(
                id = "sight_003",
                missingPersonId = "case_aarav_001",
                imageUrl = "https://images.unsplash.com/photo-1544717305-2782549b5136?w=600&auto=format&fit=crop&q=80",
                description = "Spotted near bus shelter reading a book, wearing uniform shirt.",
                latitude = 13.0382,
                longitude = 80.2155,
                locationName = "Kasi Theatre Bus Stop, Chennai",
                date = "17 Aug 2026",
                time = "11:15",
                reportedBy = "community_volunteer_3",
                reporterContact = "+91 97900 33445",
                createdAt = now - (oneDay * 1),
                similarityScore = 74,
                status = "UNDER_REVIEW"
            )
        )
    }

    fun getSamplePotentialMatches(): List<PotentialMatch> {
        val now = System.currentTimeMillis()
        val oneDay = 86400000L

        return listOf(
            PotentialMatch(
                id = "match_001",
                missingPersonId = "case_rahul_003",
                sightingId = "sight_001",
                personName = "Rahul Raj",
                personAge = 28,
                personImageUrl = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=600&auto=format&fit=crop&q=80",
                sightingImageUrl = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=600&auto=format&fit=crop&q=80",
                location = "Inorbit Mall, Madhapur, Hyderabad",
                similarityScore = 92,
                matchLevel = MatchLevel.HIGH,
                date = "16 Aug 2026",
                status = "PENDING_VERIFICATION",
                notes = "High confidence biometric face match detected from community sighting.",
                createdAt = now - (oneDay * 2)
            ),
            PotentialMatch(
                id = "match_002",
                missingPersonId = "case_ananya_002",
                sightingId = "sight_002",
                personName = "Ananya Sharma",
                personAge = 16,
                personImageUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=600&auto=format&fit=crop&q=80",
                sightingImageUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=600&auto=format&fit=crop&q=80",
                location = "MG Road Metro, Bengaluru",
                similarityScore = 87,
                matchLevel = MatchLevel.HIGH,
                date = "15 Aug 2026",
                status = "VERIFIED_BY_VOLUNTEER",
                notes = "CCTV frame matched with reported missing student case.",
                createdAt = now - (oneDay * 3)
            ),
            PotentialMatch(
                id = "match_003",
                missingPersonId = "case_aarav_001",
                sightingId = "sight_003",
                personName = "Aarav Kumar",
                personAge = 14,
                personImageUrl = "https://images.unsplash.com/photo-1544717305-2782549b5136?w=600&auto=format&fit=crop&q=80",
                sightingImageUrl = "https://images.unsplash.com/photo-1544717305-2782549b5136?w=600&auto=format&fit=crop&q=80",
                location = "Kasi Theatre Bus Stop, Chennai",
                similarityScore = 74,
                matchLevel = MatchLevel.POSSIBLE,
                date = "17 Aug 2026",
                status = "PENDING_VERIFICATION",
                notes = "Possible match. Officer assigned to check bus station cameras.",
                createdAt = now - (oneDay * 1)
            )
        )
    }

    fun getSampleCaseUpdates(caseId: String): List<CaseUpdate> {
        val now = System.currentTimeMillis()
        val oneDay = 86400000L

        return listOf(
            CaseUpdate(
                id = "upd_01",
                caseId = caseId,
                title = "Case Registered",
                description = "Missing person report filed and verified by family. Broadcast sent to nearby volunteers.",
                timestamp = now - (oneDay * 3),
                authorName = "Control Room",
                status = CaseStatus.REPORTED
            ),
            CaseUpdate(
                id = "upd_02",
                caseId = caseId,
                title = "Investigation Initiated",
                description = "Local search teams deployed. CCTV footage requested from transit hubs.",
                timestamp = now - (oneDay * 2),
                authorName = "Inspector J. Thomas",
                status = CaseStatus.UNDER_INVESTIGATION
            ),
            CaseUpdate(
                id = "upd_03",
                caseId = caseId,
                title = "AI Face Match Found",
                description = "Sighting submitted by community volunteer matched facial biometric profile with 92% similarity.",
                timestamp = now - (oneDay * 1),
                authorName = "AI Recognition System",
                status = CaseStatus.POTENTIAL_MATCH
            )
        )
    }

    fun getSampleNotifications(): List<AppNotification> {
        val now = System.currentTimeMillis()
        val oneHour = 3600000L

        return listOf(
            AppNotification(
                id = "notif_01",
                title = "Potential Match Detected",
                message = "Possible match found for Rahul Raj — 92% similarity at Inorbit Mall.",
                timestamp = now - (oneHour * 2),
                type = "MATCH",
                targetCaseId = "case_rahul_003",
                isRead = false
            ),
            AppNotification(
                id = "notif_02",
                title = "New Sighting Reported",
                message = "A community member reported a sighting for Ananya Sharma in Bengaluru.",
                timestamp = now - (oneHour * 6),
                type = "SIGHTING",
                targetCaseId = "case_ananya_002",
                isRead = false
            ),
            AppNotification(
                id = "notif_03",
                title = "Missing Person Near You",
                message = "Aarav Kumar (14 yrs) was reported missing within 3.5 km of your location.",
                timestamp = now - (oneHour * 18),
                type = "GEO_ALERT",
                targetCaseId = "case_aarav_001",
                isRead = true
            )
        )
    }
}
