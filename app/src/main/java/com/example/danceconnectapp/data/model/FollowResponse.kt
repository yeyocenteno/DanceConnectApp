package com.example.danceconnectapp.data.model

data class FollowResponse(
    val success: Boolean,
    val isFollowing: Boolean,
    val followersCount: Int
)
