package com.example.studentfood.domain.repository.place;

import com.example.studentfood.domain.model.place.Place;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface PlaceRepository {

    // =====================================================
    // READ & FALLBACK (CHIẾN LƯỢC CACHE / REMOTE)
    // =====================================================

    /**
     * Lấy dữ liệu theo chiến lược Offline-First + SWR (Stale-While-Revalidate):
     * - Nếu di chuyển < 500m & cache < 7 ngày: phát dữ liệu Room DB ngay lập tức (0ms).
     * - Nếu di chuyển >= 500m hoặc hết hạn: phát trước dữ liệu Room DB cũ (nếu có), đồng thời gọi ngầm OSM Overpass API, cập nhật Room DB và phát dữ liệu mới.
     */
    Observable<List<Place>> getPlacesObservable(double lat, double lng, double radiusInMeters, boolean forceRefresh);

    Single<List<Place>> getPlacesWithFallback(double lat, double lng, double radiusInMeters);

    Single<List<Place>> getPlacesWithFallback(double lat, double lng, double radiusInMeters, boolean forceRefresh);

    Single<List<Place>> getAll();

    /**
     * Lấy tất cả các địa điểm (có thể tính khoảng cách dựa trên tọa độ vị trí người dùng).
     */
    Single<List<Place>> getAllPlaces(double lat, double lng);

    Single<Place> getById(String placeId);

    /**
     * Theo dõi thay đổi của một địa điểm theo thời gian thực (Reactive).
     */
    Observable<Place> observeById(String placeId);

    /**
     * Lắng nghe danh sách địa điểm xung quanh vị trí chỉ định theo bán kính (hiển thị trên bản đồ).
     */
    Observable<List<Place>> observeNearby(double lat, double lng, double radiusInMeters);

    Single<List<Place>> getActive();

    /**
     * Lấy danh sách quán đang hoạt động và đã duyệt có phân trang (dùng cho trang chủ).
     */
    Single<List<Place>> getActiveApproved(int limit, int offset);

    /**
     * Tìm kiếm địa điểm theo từ khóa (kèm phân trang).
     */
    Single<List<Place>> search(String keyword, int limit, int offset);

    // =====================================================
    // FILTER & RANKING
    // =====================================================

    Single<List<Place>> getActiveByType(String placeType);

    Single<List<Place>> getByType(String placeType);

    Single<List<Place>> getByCuisine(String cuisine);

    Single<List<Place>> getByCategoryIds(String categoryId);

    Single<List<Place>> getByLocation(String locationId);

    Single<List<Place>> getByOwner(String ownerId);

    /**
     * Lấy top các quán có điểm đánh giá cao nhất.
     */
    Single<List<Place>> getTopRated(int limit);

    /**
     * Lấy top các quán thịnh hành (nhiều lượt review nhất).
     */
    Single<List<Place>> getTrendingPlaces(int limit);


    // =====================================================
    // WRITE / UPDATE / DELETE
    // =====================================================

    Completable savePlace(Place place);

    Completable insertAll(List<Place> places);

    Completable update(Place place);

    /**
     * Cập nhật điểm sao trung bình và số lượng review sau khi người dùng thêm đánh giá mới.
     */
    Completable updateRating(String placeId, float rating, int totalReviews);

    /**
     * Cập nhật tổng số lượt check-in của quán.
     */
    Completable updateCheckInCount(String placeId, int checkInCount);

    /**
     * Cập nhật trạng thái hiển thị đóng/mở cửa quán.
     */
    Completable updateActive(String placeId, boolean active);

    /**
     * Cập nhật trạng thái kiểm duyệt (Dành cho Admin).
     */
    Completable updateVerificationStatus(String placeId, Place.VerificationStatus status);

    Completable deletePlace(String id);

    /**
     * Xóa các địa điểm cache từ OSM đã hết hạn để giải phóng bộ nhớ máy.
     */
    Completable cleanupExpiredOsmCache(long maxAgeMillis);
}