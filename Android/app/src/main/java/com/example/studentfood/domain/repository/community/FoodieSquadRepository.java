package com.example.studentfood.domain.repository.community;

import androidx.lifecycle.LiveData;

import com.example.studentfood.domain.model.community.FoodBuddyRequest;
import com.example.studentfood.domain.model.community.FoodieMeetup;
import com.example.studentfood.domain.model.community.FoodieSquadMember;
import com.example.studentfood.domain.model.chat.Message;
import com.example.studentfood.domain.model.place.Place;
import com.example.studentfood.feature.community.friends.FoodieSquad;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface FoodieSquadRepository {

    // ========================== SQUAD ==========================
    Single<List<FoodieSquad>> getAllSquads();

    Single<FoodieSquad> getSquadById(String squadId);

    Single<FoodieSquad> createSquad(String name, String emoji, String description, String category, String location);

    Single<Boolean> toggleJoinSquad(String squadId, String userId);

    Single<List<FoodieSquadMember>> getSquadMembers(String squadId);

    Single<List<Place>> getSquadTopPlaces(String squadId);

    // ========================== KÈO ĐI ĂN (MEETUPS) ==========================
    Single<List<FoodieMeetup>> getSquadMeetups(String squadId);

    Single<FoodieMeetup> createMeetup(FoodieMeetup meetup);

    Single<FoodieMeetup> toggleJoinMeetup(String meetupId, String userId, String userName, String userAvatar);

    // ========================== FOOD BUDDY ==========================
    Single<List<FoodBuddyRequest>> getFoodBuddyRequests(String universityFilter);

    Single<FoodBuddyRequest> createFoodBuddyRequest(FoodBuddyRequest request);

    Single<FoodBuddyRequest> toggleFoodBuddyInterest(String requestId, String userId, String userName);

    // ========================== SQUAD CHAT ==========================
    LiveData<List<Message>> getSquadMessages(String squadId);

    Completable sendSquadMessage(String squadId, String senderId, String senderName, String content);
}
