package com.example.studentfood.feature.student.nearby

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalShimmer

/**
 * Khung shimmer danh sách địa điểm gần bạn (Nearby).
 * Tái sử dụng [HomePlaceVerticalShimmer] để đồng bộ hiệu ứng với Home.
 */
@Composable
fun NearbyPlacesShimmer(
    count: Int = 4,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HomePlaceVerticalShimmer(count = count)
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Preview(showBackground = true, name = "Nearby Shimmer - Light")
@Composable
private fun NearbyPlacesShimmerLightPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            NearbyPlacesShimmer(modifier = Modifier.padding(16.dp))
        }
    }
}

@Preview(showBackground = true, name = "Nearby Shimmer - Dark")
@Composable
private fun NearbyPlacesShimmerDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentAmbientBackground {
            NearbyPlacesShimmer(modifier = Modifier.padding(16.dp))
        }
    }
}
