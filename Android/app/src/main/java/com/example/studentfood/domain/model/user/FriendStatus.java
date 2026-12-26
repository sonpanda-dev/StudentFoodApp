package com.example.studentfood.domain.model.user;

import com.example.studentfood.domain.model.auth.*;
import com.example.studentfood.domain.model.chat.*;
import com.example.studentfood.domain.model.common.*;
import com.example.studentfood.domain.model.community.*;
import com.example.studentfood.domain.model.place.*;
import com.example.studentfood.domain.model.user.*;

/** Quan hệ giữa người đang đăng nhập và người được xem hồ sơ. */
public enum FriendStatus {
    /** Chưa có quan hệ gì. */
    NONE,
    /** Mình đã gửi lời mời, đang chờ họ chấp nhận. */
    REQUEST_SENT,
    /** Họ đã gửi lời mời cho mình, đang chờ mình phản hồi. */
    REQUEST_RECEIVED,
    /** Đã là bạn bè. */
    FRIENDS
}