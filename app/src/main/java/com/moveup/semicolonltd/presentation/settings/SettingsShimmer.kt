package com.moveup.semicolonltd.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.moveup.semicolonltd.presentation.common.ShimmerBox

@Composable
fun SettingsShimmer() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Profile Header Placeholder
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShimmerBox(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                ShimmerBox(
                    modifier = Modifier
                        .width(120.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
                ShimmerBox(
                    modifier = Modifier
                        .width(80.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        
        // Settings Sections Placeholders
        repeat(3) {
            // Section Header
            ShimmerBox(
                modifier = Modifier
                    .width(100.dp)
                    .height(24.dp)
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            
            // Section Items Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                 repeat(2) {
                     Row(modifier = Modifier.padding(vertical = 12.dp)) {
                         ShimmerBox(
                             modifier = Modifier
                                 .size(24.dp)
                                 .clip(CircleShape)
                         )
                         Spacer(modifier = Modifier.width(16.dp))
                         ShimmerBox(
                             modifier = Modifier
                                 .fillMaxWidth(0.7f)
                                 .height(20.dp)
                                 .clip(RoundedCornerShape(4.dp))
                         )
                     }
                 }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
