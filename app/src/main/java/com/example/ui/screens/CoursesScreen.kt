package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Course
import com.example.data.model.MockData
import com.example.ui.viewmodel.LearningViewModel

@Composable
fun CoursesScreen(
    viewModel: LearningViewModel,
    onNavigateToCourse: (Course) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()

    val filteredCourses = if (searchQuery.isBlank()) {
        MockData.courses
    } else {
        MockData.courses.filter {
            it.titleEn.contains(searchQuery, ignoreCase = true) ||
            it.titleHi.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("courses_screen")
    ) {
        Text(
            text = viewModel.translate("Browse Curriculums", "पाठ्यक्रम ब्राउज़ करें"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = viewModel.translate("Select a course to start offline reading & practice tests", "ऑफ़लाइन अध्ययन और मॉक टेस्ट शुरू करने के लिए पाठ्यक्रम चुनें"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (filteredCourses.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = viewModel.translate("No matching course found.", "कोई मेल खाता हुआ पाठ्यक्रम नहीं मिला।"),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredCourses) { course ->
                    FeaturedClassItem(
                        course = course,
                        viewModel = viewModel,
                        onClick = { onNavigateToCourse(course) }
                    )
                }
            }
        }
    }
}
