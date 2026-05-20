package com.example.fution.ui.screens.subjects

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fution.ui.theme.FutionTheme

@Composable
fun SubjectListItem(
    slug: String,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val icon = when {
        slug.contains("database", ignoreCase = true) ||
                slug.contains("sql", ignoreCase = true) -> Icons.Default.Storage

        slug.contains("html", ignoreCase = true) ||
                slug.contains("css", ignoreCase = true) -> Icons.Default.Language

        else -> Icons.Default.Code
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(FutionTheme.colors.panelBg)
            .border(
                width = 1.dp,
                color = FutionTheme.colors.appBorder,
                shape = RoundedCornerShape(28.dp)
            )
            .clickable {
                onClick()
            }
            .padding(22.dp)
    ) {

        // TOP SECTION

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // BIG ICON CONTAINER

            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(FutionTheme.colors.appBg)
                    .border(
                        1.dp,
                        FutionTheme.colors.appBorder,
                        RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = FutionTheme.colors.appText,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(18.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                // SMALL LABEL

                Text(
                    text = "LEARNING PATH",
                    color = FutionTheme.colors.appMuted,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                // TITLE

                Text(
                    text = title,
                    color = FutionTheme.colors.appText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // DESCRIPTION CARD

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(FutionTheme.colors.appBg)
                .padding(18.dp)
        ) {

            Text(
                text = description,
                color = FutionTheme.colors.appMuted,
                fontSize = 14.sp,
                lineHeight = 24.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // FOOTER

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(FutionTheme.colors.appText)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = slug.uppercase(),
                    color = FutionTheme.colors.appMuted,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    maxLines = 1
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Explore",
                    color = FutionTheme.colors.appText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(FutionTheme.colors.appBg),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = FutionTheme.colors.appText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
