package com.example.studentfood.feature.home.leaderboard

import com.example.studentfood.domain.model.community.PostLeaderboard
import com.example.studentfood.domain.model.place.PlaceLeaderboard
import com.example.studentfood.domain.model.place.ReviewLeaderboard
import com.example.studentfood.domain.model.user.UniversityLeaderboard
import com.example.studentfood.domain.model.user.UserLeaderboard

class LeaderboardUiModel(
    reviewList: MutableList<ReviewLeaderboard?>?,
    postList: MutableList<PostLeaderboard?>?,
    userList: MutableList<UserLeaderboard?>?,
    placeList: MutableList<PlaceLeaderboard?>?,
    universityList: MutableList<UniversityLeaderboard?>?
) {
    @JvmField
    val reviewList: MutableList<ReviewLeaderboard?>
    @JvmField
    val postList: MutableList<PostLeaderboard?>
    val userList: MutableList<UserLeaderboard?>
    val restaurantList: MutableList<PlaceLeaderboard?>
    val universityList: MutableList<UniversityLeaderboard?>

    constructor(
        userList: MutableList<UserLeaderboard?>?,
        restaurantList: MutableList<PlaceLeaderboard?>?
    ) : this(
        ArrayList<ReviewLeaderboard?>(),
        ArrayList<PostLeaderboard?>(),
        userList,
        restaurantList,
        ArrayList<UniversityLeaderboard?>()
    )

    init {
        this.reviewList = if (reviewList != null) reviewList else ArrayList<ReviewLeaderboard?>()
        this.postList = if (postList != null) postList else ArrayList<PostLeaderboard?>()
        this.userList = if (userList != null) userList else ArrayList<UserLeaderboard?>()
        this.restaurantList = if (placeList != null) placeList else ArrayList<PlaceLeaderboard?>()
        this.universityList =
            if (universityList != null) universityList else ArrayList<UniversityLeaderboard?>()
    }
}
