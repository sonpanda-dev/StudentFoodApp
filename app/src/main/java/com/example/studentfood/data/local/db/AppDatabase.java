package com.example.studentfood.data.local.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.studentfood.data.local.dao.AdminDao;
import com.example.studentfood.data.local.dao.CategoryDao;
import com.example.studentfood.data.local.dao.CommentDao;
import com.example.studentfood.data.local.dao.FavoriteDao;
import com.example.studentfood.data.local.dao.ImageDao;
import com.example.studentfood.data.local.dao.InteractionDao;
import com.example.studentfood.data.local.dao.LocationDao;
import com.example.studentfood.data.local.dao.MenuCategoryDao;
import com.example.studentfood.data.local.dao.MenuItemDao;
import com.example.studentfood.data.local.dao.OwnerDao;
import com.example.studentfood.data.local.dao.PlaceCategoryDao;
import com.example.studentfood.data.local.dao.PlaceClaimDao;
import com.example.studentfood.data.local.dao.PlaceDao;
import com.example.studentfood.data.local.dao.PlaceStatsDao;
import com.example.studentfood.data.local.dao.PostDao;
import com.example.studentfood.data.local.dao.ReviewDao;
import com.example.studentfood.data.local.dao.RoleDao;
import com.example.studentfood.data.local.dao.SearchHistoryDao;
import com.example.studentfood.data.local.dao.StudentDao;
import com.example.studentfood.data.local.dao.UserDao;
import com.example.studentfood.data.local.dao.NotificationDao;
import com.example.studentfood.data.local.dao.CommunityGroupDao;
import com.example.studentfood.data.local.dao.MealReceiptDao;
import com.example.studentfood.data.local.dao.ConversationDao;
import com.example.studentfood.data.local.dao.ConversationMemberDao;
import com.example.studentfood.data.local.dao.MessageDao;
import com.example.studentfood.data.local.dao.AttachmentDao;
import com.example.studentfood.data.local.dao.PromotionDao;
import com.example.studentfood.data.local.dao.ReportDao;
import com.example.studentfood.data.local.dao.FollowDao;
import com.example.studentfood.data.local.dao.CheckInDao;

import com.example.studentfood.data.local.entity.*;

@Database(
        entities = {
                RoleEntity.class,
                LocationEntity.class,
                UserEntity.class,
                StudentEntity.class,
                OwnerEntity.class,
                AdminEntity.class,

                CategoryEntity.class,
                PlaceEntity.class,
                PlaceCategoryEntity.class,

                MenuCategoryEntity.class,
                MenuItemEntity.class,

                ReviewEntity.class,
                PostEntity.class,
                CommentEntity.class,

                ImageEntity.class,

                PlaceStatsEntity.class,
                InteractionEntity.class,
                FavoriteEntity.class,
                SearchHistoryEntity.class,

                PlaceClaimEntity.class,
                NotificationEntity.class,
                CommunityGroupEntity.class,
                MealReceiptEntity.class,
                ConversationEntity.class,
                ConversationMemberEntity.class,
                MessageEntity.class,
                AttachmentEntity.class,
                PromotionEntity.class,
                ReportEntity.class,
                FollowEntity.class,
                CheckInEntity.class
        },
        version = 2,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {

        if (INSTANCE == null) {

            synchronized (AppDatabase.class) {

                if (INSTANCE == null) {

                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "studentfood.db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }

        return INSTANCE;
    }

    // DAO

    public abstract RoleDao roleDao();

    public abstract LocationDao locationDao();

    public abstract UserDao userDao();

    public abstract StudentDao studentDao();

    public abstract OwnerDao ownerDao();

    public abstract AdminDao adminDao();

    public abstract CategoryDao categoryDao();

    public abstract PlaceDao placeDao();

    public abstract PlaceCategoryDao placeCategoryDao();

    public abstract MenuCategoryDao menuCategoryDao();

    public abstract MenuItemDao menuItemDao();

    public abstract ReviewDao reviewDao();

    public abstract PostDao postDao();

    public abstract CommentDao commentDao();

    public abstract ImageDao imageDao();

    public abstract PlaceStatsDao placeStatsDao();

    public abstract InteractionDao interactionDao();

   public abstract FavoriteDao favoriteDao();

    public abstract SearchHistoryDao searchHistoryDao();

    public abstract PlaceClaimDao placeClaimDao();

    public abstract NotificationDao notificationDao();

    public abstract CommunityGroupDao communityGroupDao();

    public abstract MealReceiptDao mealReceiptDao();

    public abstract ConversationDao conversationDao();

    public abstract ConversationMemberDao conversationMemberDao();

    public abstract MessageDao messageDao();

    public abstract AttachmentDao attachmentDao();

    public abstract PromotionDao promotionDao();

    public abstract ReportDao reportDao();

    public abstract FollowDao followDao();

    public abstract CheckInDao checkInDao();
}