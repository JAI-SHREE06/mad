package com.example.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CaseStatus
import com.example.data.model.MatchLevel
import com.example.ui.theme.MatchHigh
import com.example.ui.theme.MatchLow
import com.example.ui.theme.MatchPossible
import com.example.ui.theme.StatusInvestigation
import com.example.ui.theme.StatusPotentialMatch
import com.example.ui.theme.StatusReported
import com.example.ui.theme.StatusResolved
import com.example.ui.theme.StatusVerified

@Composable
fun StatusBadge(status: CaseStatus, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (status) {
        CaseStatus.REPORTED -> Pair(Color(0xFFF9DEDC), Color(0xFF410E0B))
        CaseStatus.UNDER_INVESTIGATION -> Pair(Color(0xFFEADDFF), Color(0xFF21005D))
        CaseStatus.POTENTIAL_MATCH -> Pair(Color(0xFFFFD8E4), Color(0xFF31111D))
        CaseStatus.VERIFIED -> Pair(Color(0xFFE8DEF8), Color(0xFF1D192B))
        CaseStatus.RESOLVED -> Pair(Color(0xFFD2F8D2), Color(0xFF14532D))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(
            text = status.label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun MatchLevelBadge(level: MatchLevel, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (level) {
        MatchLevel.HIGH -> Pair(MatchHigh.copy(alpha = 0.15f), MatchHigh)
        MatchLevel.POSSIBLE -> Pair(MatchPossible.copy(alpha = 0.15f), MatchPossible)
        MatchLevel.LOW -> Pair(MatchLow.copy(alpha = 0.15f), MatchLow)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = level.label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
