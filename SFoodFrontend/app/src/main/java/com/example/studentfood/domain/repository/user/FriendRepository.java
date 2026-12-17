package com.example.studentfood.domain.repository.user;

import com.example.studentfood.domain.model.user.Friend;
import com.example.studentfood.domain.model.user.FriendStatus;
import com.example.studentfood.domain.model.user.User;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;

public interface FriendRepository {

    /** Lấy danh sách bạn bè đã lưu trong máy. */
    Observable<List<Friend>> getFriends(String myUserId);

    /** Theo dõi realtime quan hệ giữa hai người. Phát lại mỗi khi bên kia chấp nhận / hủy. */
    Observable<FriendStatus> observeStatus(String myUserId, String otherUserId);

    /** Gửi lời mời kết bạn, đồng thời tạo notification cho người nhận. */
    Completable sendRequest(User me, String toUserId);

    /** Chấp nhận lời mời của requesterId, đồng thời báo lại cho người gửi. */
    Completable acceptRequest(User me, String requesterId);

    /** Hủy lời mời đã gửi, từ chối lời mời nhận được, hoặc hủy kết bạn. */
    Completable removeRelation(String myUserId, String otherUserId);
}
