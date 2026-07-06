package com.moveup.semicolonltd.presentation.profile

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
fun ProfileEditShimmer() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile Image Placeholder
        ShimmerBox(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Form Fields Placeholders
        repeat(6) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                // Label
                ShimmerBox(
                    modifier = Modifier
                        .width(100.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Text Field
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Save Button Placeholder
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(25.dp))
        )
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}
