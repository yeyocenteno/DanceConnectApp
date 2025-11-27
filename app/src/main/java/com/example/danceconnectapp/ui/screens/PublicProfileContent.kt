package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicProfileContent(
    profile: UserProfile,
    onToggleFollow: () -> Unit
) {
    val userPosts = profile.posts ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // =============== 1. HEADER: SOLO NOMBRE ==================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = profile.username ?: "Usuario",
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color.Black
            )
        }

        // =============== 2. FOTO + STATS ==================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberAsyncImagePainter(profile.profileImageUrl),
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(20.dp))

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatColumn(profile.postCount, "Posts")
                StatColumn(profile.followerCount, "Seguidores")
                StatColumn(profile.followingCount, "Seguidos")
            }
        }

        // =============== 3. BIO ==================
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = profile.bio.orEmpty().ifEmpty { "Sin biografía." },
                fontSize = 14.sp,
                color = Color.Black
            )

            if (profile.favoriteStyles.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = profile.favoriteStyles.joinToString(" • "),
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }

        // =============== 4. BOTÓN SEGUIR ==================
        Button(
            onClick = onToggleFollow,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (profile.isFollowing)
                    Color(0xFFE0E0E0) else MaterialTheme.colorScheme.primary,
                contentColor = if (profile.isFollowing) Color.Black else Color.White
            )
        ) {
            Text(if (profile.isFollowing) "Siguiendo" else "Seguir")
        }

        Divider(Modifier.padding(top = 16.dp))

        // =============== 5. POSTS ==================
        if (userPosts.isEmpty()) {
            EmptyClassesMessage()
        } else {
            UserClassesGrid(classes = userPosts, onClassClick = {})
        }
    }
}
