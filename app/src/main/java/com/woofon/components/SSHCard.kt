package com.woofon.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.woofon.data.viewmodels.models.SSHModel

@Composable
fun SSHCard(
    model: SSHModel,
    isSelected: Boolean,
    onClick: (SSHModel) -> Unit,
    onLongClick: (SSHModel) -> Unit
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .combinedClickable(
                indication = null,
                interactionSource = null,
                onClick = { onClick(model) },
                onLongClick = { onLongClick(model) }
            ),
        border = if (isSelected) BorderStroke(
            2.dp,
            MaterialTheme.colorScheme.onPrimary
        ) else BorderStroke(2.dp, Color.Transparent),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(model.deviceName, style = MaterialTheme.typography.titleMedium)
            Text("${model.username}@${model.host}", style = MaterialTheme.typography.titleMedium)
        }
    }
}
