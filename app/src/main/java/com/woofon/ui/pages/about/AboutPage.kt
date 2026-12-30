package com.woofon.ui.pages.about

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.woofon.PreviewScreen
import com.woofon.R
import com.woofon.theme.Typography
import com.woofon.theme.WoofOnTheme
import compose.icons.SimpleIcons
import compose.icons.simpleicons.Reddit
import compose.icons.simpleicons.Telegram

@Composable
fun AboutPage() {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.padding(top = 180.dp))
            Image(
                painter = painterResource(R.drawable.woofon_icon),
                contentDescription = null,
                modifier = Modifier.size(120.dp)
            )
            Spacer(Modifier.padding(top = 8.dp))
            Text(
                text = "WoofOn",
                style = Typography.titleLarge
            )
            Spacer(Modifier.padding(top = 40.dp))
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 40.dp),

                ) {
                Text(
                    text = stringResource(R.string.about_greeting),
                    style = Typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Spacer(Modifier.padding(vertical = 6.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text(
                        text = stringResource(R.string.about_main_text),
                        style = Typography.titleMedium.copy(lineHeight = 18.sp),
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.padding(vertical = 25.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SocialCard(SimpleIcons.Telegram, "https://t.me/trueprogrammerinjir")
                    SocialCard(SimpleIcons.Reddit, "https://www.reddit.com/user/Chpek08/")
                }
            }
        }
    }
}

@Composable
fun SocialCard(icon: ImageVector, uri: String) {
    val uriHandler = LocalUriHandler.current
    OutlinedCard(
        modifier = Modifier
            .size(height = 45.dp, width = 85.dp)
            .clickable(
                onClick = { uriHandler.openUri(uri) }
            ),
        shape = RoundedCornerShape(32.dp),
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@PreviewScreen
@Composable
private fun AboutPagePreview() {
    WoofOnTheme {
        AboutPage()
    }
}
