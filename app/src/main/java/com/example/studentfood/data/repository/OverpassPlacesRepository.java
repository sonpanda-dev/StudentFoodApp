package com.example.studentfood.data.repository;
//Nếu mấy file trước là “gọi API” thì file này là não điều phối (Repository).
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.PlaceEntity;
import com.example.studentfood.data.local.mapper.PlaceMapper;
import com.example.studentfood.data.local.dao.PlaceDao;
import com.example.studentfood.data.remote.api.MapLinksApi;
import com.example.studentfood.data.remote.api.OverPassApiService;
import com.example.studentfood.data.remote.client.RetrofitClient;
import com.example.studentfood.data.remote.dto.OverpassResponse;
import com.example.studentfood.data.remote.dto.OverpassElement;
import com.example.studentfood.data.remote.mapper.OverpassMapper;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.model.Location;
import com.example.studentfood.domain.model.Image;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Gọi API (Overpass)
 * Cache dữ liệu (RAM)
 * Lưu DB local (SQLite)
 * Fallback khi lỗi mạng
 * Convert dữ liệu → model dùng trong app
 */
public class OverpassPlacesRepository {

    private static final String TAG = "OverpassPlacesRepo";
    
    // CACHE_TTL_MS là thời gian sống của cache, tính bằng miligiây; ở đây là 5 phút.
    // Nó xác định khoảng thời gian mà dữ liệu cache được coi là hợp lệ.
    // Khi hết thời gian đó, cache sẽ bị xóa.
    private static final long CACHE_TTL_MS = 5 * 60 * 1000; // 5 minutes TTL

    //CACHE_DISTANCE_THRESHOLD_KM là ngưỡng khoảng cách,
    // tức là nếu dữ liệu cache có vị trí nằm trong bán kính 0,5 km so với vị trí hiện tại,
    // thì nó được coi là hợp lệ.
    private static final double CACHE_DISTANCE_THRESHOLD_MET = 500; // 500 meters
    
    // khai báo một biến tĩnh (static) dùng để lưu giữ thể hiện duy nhất của lớp (singleton).
    // Khi bạn gọi getInstance(), nếu biến này chưa được khởi tạo (lần đầu tiên),
    // nó sẽ tạo mới một instance. Sau đó, mọi lần gọi sau đều trả về cùng một instance này,
    // đảm bảo rằng toàn bộ class chỉ có một thể hiện duy nhất.
    private static OverpassPlacesRepository instance;

    // apiService được khởi tạo bằng cách gọi Retrofit,
    // sử dụng interface OverpassPlacesApiService.
    // Tức là, nó chính là cầu nối, giúp bạn gọi các endpoint của Overpass API.
    // Khi bạn gọi apiService.getPoisByQuery(),
    // Retrofit sẽ tự động thực hiện request mạng, convert JSON thành DTO,
    // và trả kết quả về để bạn xử lý.
    private final OverPassApiService apiService;

    //mainHandler được khởi tạo bằng Handler(Looper.getMainLooper()),
    // tức là nó được chạy trên luồng chính.
    // Dùng nó để post các kết quả (khi API trả về) lên giao diện,
    // đảm bảo rằng các callback (gọi onSuccess hoặc onError) được chạy trên main thread,
    // giúp tránh lỗi khi cập nhật UI từ luồng nền.
    private final Handler mainHandler;

    //Biến context này chính là ngữ cảnh của ứng dụng,
    // thường được dùng để truy cập vào các tài nguyên,
    // ví dụ như cơ sở dữ liệu, file, hoặc các dịch vụ của hệ thống.
    // Trong lớp này, nó được dùng để lấy database (qua DBHelper) và đảm bảo các thao tác cục bộ như insert, lấy dữ liệu,
    // được thực hiện trong ngữ cảnh ứng dụng.
    private final Context context;
    
    //ConcurrentHashMap với kiểu key là chuỗi và giá trị là CachedData.
    // Đây là một bộ nhớ đệm (cache) trong RAM, được dùng để lưu trữ dữ liệu POI tạm thời.
    // Mỗi khi có kết quả mới, bạn sẽ lưu vào map này, gắn với một key (tạo từ vị trí và bán kính),
    // để sau đó nhanh chóng kiểm tra xem có dữ liệu phù hợp chưa, trước khi phải gọi lại API.
    private final Map<String, CachedData> memoryCache = new ConcurrentHashMap<>();
    
    //
    private final PlaceDao placeDAO;
    private final ExecutorService executorService;

    //Contructor
    private OverpassPlacesRepository(Context context) {
        this.context = context.getApplicationContext();
        this.apiService = RetrofitClient.getOverpassInstance().create(OverPassApiService.class);
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.placeDAO = AppDatabase.getInstance(context).placeDao();
        this.executorService = Executors.newFixedThreadPool(4); // Quản lý tối đa 4 luồng chạy nền
    }

    //àm này thực hiện mô hình Singleton. Nó đảm bảo rằng chỉ có một thể hiện duy nhất của OverpassPlacesRepository được tạo ra.
    // Khi gọi hàm, nó sẽ kiểm tra xem instance đã tồn tại chưa.
    // Nếu chưa, nó sẽ khởi tạo một instance mới bằng cách gọi constructor với context.
    // Sau đó, nó luôn trả về instance duy nhất này.
    // Việc đồng bộ (synchronized) đảm bảo an toàn khi nhiều luồng truy cập cùng lúc.
    public static synchronized OverpassPlacesRepository getInstance(Context context) {
        if (instance == null) {
            instance = new OverpassPlacesRepository(context);
        }
        return instance;
    }
    
        
//    @Deprecated
//    public static synchronized OverpassPlacesRepository getInstance() {
//        return instance;
//    }

    //đây là một interface callback mà bạn định nghĩa để xử lý kết quả trả về.
    // Nó có hai phương thức: onSuccess(), dùng khi lấy được dữ liệu thành công, và onError(), dùng khi có lỗi.
    // Nhờ interface này, bạn có thể truyền vào những hàm khác nhau để xử lý dữ liệu,
    // ví dụ như cập nhật UI hoặc thông báo lỗi cho người dùng.
    public interface PlacesCallback<T> {
        void onSuccess(List<T> items);
        void onError(String errorMessage);
    }
    
    /**
     * (inner class) dùng để lưu trữ dữ liệu cache.
     */
    private static class CachedData {
        final List<Place> places;
        final double latitude;
        final double longitude;
        final long timestamp;
        final String cacheKey;
        
        CachedData(List<Place> places, double latitude, double longitude, String cacheKey) {
            this.places = new ArrayList<>(places);
            this.latitude = latitude;
            this.longitude = longitude;
            this.timestamp = System.currentTimeMillis();
            this.cacheKey = cacheKey;
        }
        
        boolean isValid(double currentLat, double currentLng) {
            // So sánh thời gian hiện tại với thời điểm mà cache được lưu,
            // xem đã quá thời gian TTL chưa. Nếu hết thời gian, thì cache bị coi là hết hạn.
            boolean isValidTtl = (System.currentTimeMillis() - timestamp) < CACHE_TTL_MS;
            if (!isValidTtl) {
                Log.d(TAG, "Bộ nhớ đệm đã hết hạn theo thời gian TTL");
                return false;
            }
            
            // Tính khoảng cách giữa vị trí hiện tại và vị trí lưu cache,
            // nếu khoảng cách lớn hơn ngưỡng (0,5 km), thì cache cũng bị coi là không hợp lệ.

            float[] distance = new float[1];
            android.location.Location.distanceBetween(
                currentLat, currentLng, latitude, longitude, distance);

            
            boolean isValidDistance = distance[0] < CACHE_DISTANCE_THRESHOLD_MET;
            if (!isValidDistance) {
                Log.d(TAG, "Bộ nhớ đệm không hợp lệ do khoảng cách: " + distance[0] + "m (Ngưỡng: " + CACHE_DISTANCE_THRESHOLD_MET + "m)");
                return false;
            }
            
            return true;
        }
    }
    public void clearMemoryCache() {
        Log.d(TAG, "Clearing memory cache...");
        memoryCache.clear();
    }

    // Hàm này là để lấy các điểm quan tâm (POI) trong một vùng, dựa trên vị trí (latitude, longitude) và bán kính (radius).
    public void getUnifiedPois(double lat, double lng, int radiusMeters, boolean forceRefresh, PlacesCallback<Place> callback) {
        Log.d(TAG, "=== BẮT ĐẦU SỬ DỤNG POIS THỐNG NHẤT ===");
        Log.d(TAG, "Location: " + lat + ", " + lng + ", Radius: " + radiusMeters + ", Force: " + forceRefresh);

        if (forceRefresh) {
            clearMemoryCache();
        }

        // tạo ra một "cache key" duy nhất dựa trên tọa độ và bán kính, để làm chìa khóa cho cache.
        String cacheKey = generateCacheKey(lat, lng, radiusMeters);

        // Nếu không ép buộc refresh, thử lấy từ cache
        if (!forceRefresh) {
            CachedData cachedData = memoryCache.get(cacheKey);
            if (cachedData != null && cachedData.isValid(lat, lng)) {
                Log.d(TAG, "Returning cached data: " + cachedData.places.size() + " places");
                mainHandler.post(() -> callback.onSuccess(new ArrayList<>(cachedData.places)));
                return;
            }
            
            // Nếu không có cache RAM, load thử từ DB để hiện nhanh
            loadFromLocalDb(lat, lng, callback);
        }
        
        // Xóa mục cache hết hạn
        cleanExpiredCache();
        
        // 3. Đoạn này là bước cuối cùng khi bạn chưa có dữ liệu cache phù hợp.
        // Nó sẽ tạo ra một truy vấn tối ưu (query) dựa trên vị trí và bán kính, rồi gọi trực tiếp API.
        // Khi có phản hồi, nếu thành công, nó sẽ chuyển đổi dữ liệu POI, cập nhật cache, lưu vào DB cục bộ, và gọi callback để thông báo kết quả.
        // Nếu API lỗi, nó sẽ thử lấy dữ liệu từ cache dự phòng.

        String query = buildOptimizedQuery(lat, lng, radiusMeters);
        Log.d(TAG, "Thực thi yêu cầu mạng với khóa: " + cacheKey);

        apiService.getPoisByQuery(query).enqueue(new Callback<OverpassResponse>() {
            //Chức năng của hàm này là xử lý kết quả trả về khi yêu cầu mạng thành công.
            @Override
            public void onResponse(Call<OverpassResponse> call, Response<OverpassResponse> response) {
                Log.d(TAG, "=== API RESPONSE ===");

                if (response.isSuccessful() && response.body() != null) {
                    OverpassResponse apiResponse = response.body();
                    Log.d(TAG, "=== API SUCCESS ===");
                    if (apiResponse == null || apiResponse.getElements() == null) {
                        Log.w(TAG, "API thành công nhưng phản hồi/các phần tử trả về là null.");
                        mainHandler.post(() -> callback.onSuccess(new ArrayList<>()));
                        return;
                    }

                    Log.d(TAG, "các phần tử thô đã được nhận: " + apiResponse.getElements().size());

                    List<Place> places = convertToPoiList(apiResponse.getElements(), lat, lng, null);
                    Log.d(TAG, "Các điểm quan tâm (POI) đã được ánh xạ thành công: " + places.size());

                    // Update memory cache - CẢ KHI RỖNG để tránh gọi API liên tục cho cùng 1 tọa độ rỗng
                    memoryCache.put(cacheKey, new CachedData(places, lat, lng, cacheKey));
                    
                    if (!places.isEmpty()) {
                        // Save to local DB asynchronously
                        saveToLocalDbAsync(places);
                    }

                    // Always notify callback even if list is empty
                    mainHandler.post(() -> callback.onSuccess(places));
                } else {
                    String errorMsg = "HTTP " + response.code();
                    if (response.errorBody() != null) {
                        try {
                            errorMsg += ": " + response.errorBody().string();
                        } catch (Exception e) {
                            errorMsg += " (error body unreadable)";
                        }
                    }

                    final String finalErrorMsg = errorMsg;

                    Log.e(TAG, "=== API ERROR ===");
                    Log.e(TAG, "Error: " + finalErrorMsg);

                    // On error, try fallback to cached data if available
                    CachedData fallbackData = findBestFallbackCache(lat, lng);
                    if (fallbackData != null) {
                        Log.d(TAG, "Using fallback cache: " + fallbackData.places.size() + " places");
                        mainHandler.post(() -> callback.onSuccess(new ArrayList<>(fallbackData.places)));
                    } else {
                        mainHandler.post(() -> callback.onError(finalErrorMsg));
                    }
                }
            }
//           //Chức năng của hàm này là xử lý tình huống khi yêu cầu mạng thất bại.
            @Override
            public void onFailure(Call<OverpassResponse> call, Throwable t) {
                Log.e(TAG, "=== API FAILURE ===");
                Log.e(TAG, "Failure: " + t.getMessage());
                
                final String errorMsg = "Network error: " + t.getMessage();
                
                // On error, try fallback to cached data if available
                CachedData fallbackData = findBestFallbackCache(lat, lng);
                if (fallbackData != null) {
                    Log.d(TAG, "Using fallback cache: " + fallbackData.places.size() + " places");
                    mainHandler.post(() -> callback.onSuccess(new ArrayList<>(fallbackData.places)));
                } else {
                    mainHandler.post(() -> callback.onError(errorMsg));
                }
            }
        });
    }

    /**
     * Hàm này có chức năng tạo ra một khóa (key) cho cache, dựa trên tọa độ vĩ độ (lat), kinh độ (lng) và bán kính (radius).
     */
    private String generateCacheKey(double lat, double lng, int radius) {
        return String.format(java.util.Locale.US, "%.4f,%.4f,%d", lat, lng, radius);
    }
    
    /**
     * Hàm này xây dựng một truy vấn Overpass tối ưu dựa trên vị trí (vĩ độ, kinh độ) và bán kính.
     * Truy vấn bao gồm việc tìm các nút, đường, và quan hệ (nwr) trong phạm vi đã chỉ định, với các thẻ tiện nghi (amenity) và cửa hàng (shop) đa dạng
     */
    private String buildOptimizedQuery(double lat, double lng, int radiusMeters) {
        // IMPROVED QUERY - Include nodes, ways, and relations (nwr) and use 'out center'
        // Added more comprehensive amenity and shop tags for Vietnam context (milk tea, snacks, etc.)
        String query = "[out:json][timeout:30];\n" +
                "(\n" +
                "  nwr[\"amenity\"~\"restaurant|cafe|fast_food|food_court|vending_machine|marketplace|pub|bar|bistro|canteen|ice_cream|tea_shop|tea\"](around:" + radiusMeters + "," + lat + "," + lng + ");\n" +
                "  nwr[\"shop\"~\"supermarket|convenience|grocery|bakery|marketplace|coffee|tea|beverages|bubble_tea|confectionery|variety_store|kiosk|general|organic\"](around:" + radiusMeters + "," + lat + "," + lng + ");\n" +
                "  nwr[\"cuisine\"~\"street_food|local_food|pho|noodle|rice|bubble_tea|coffee|tea|milk_tea|fried_chicken|pizza|burger\"](around:" + radiusMeters + "," + lat + "," + lng + ");\n" +
                ");\n" +
                "out center;";
        
        Log.d(TAG, "=== TRUY VẤN VƯỢT QUA ĐƯỢC CẢI TIẾN (MỞ RỘNG) ===");
        Log.d(TAG, "Location: " + lat + ", " + lng + ", Radius: " + radiusMeters + "m");
        Log.d(TAG, "Query: " + query);
        
        return query;
    }
    
    /**
     * Chức năng của hàm này là tải dữ liệu POI từ cơ sở dữ liệu cục bộ, để phản hồi nhanh cho giao diện.
     * Nó chạy trong một luồng riêng lấy tất cả các địa điểm từ DB, tính khoảng cách của từng địa điểm so với vị trí hiện tại,
     * lọc ra những địa điểm trong bán kính 1,5 km, sắp xếp theo khoảng cách gần nhất, rồi gọi callback để cập nhật UI với dữ liệu đó.
     */
    private void loadFromLocalDb(double lat, double lng, PlacesCallback<Place> callback) {
        executorService.execute(() -> {
            try {
                List<PlaceEntity> localEntities = placeDAO.getAll().blockingGet();
                List<Place> localPois = new ArrayList<>();
                for (PlaceEntity entity : localEntities) {
                    localPois.add(PlaceMapper.toDomain(entity));
                }
                List<Place> nearbyLocal = new ArrayList<>();
                
                for (Place p : localPois) {
                    p.calculateDistance(lat, lng);
                    if (p.getDistance() <= 1.5) { // 1.5km radius
                        nearbyLocal.add(p);
                    }
                }
                
                nearbyLocal.sort((a, b) -> Double.compare(a.getDistance(), b.getDistance()));
                
                Log.d(TAG, "Local DB loaded: " + nearbyLocal.size() + " places");
                if (!nearbyLocal.isEmpty()) {
                    mainHandler.post(() -> callback.onSuccess(nearbyLocal));
                }
            } catch (Exception e) {
                Log.e(TAG, "Error loading from local DB: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * lưu danh sách các địa điểm (places) vào cơ sở dữ liệu cục bộ một cách không đồng bộ.
     * Nó kiểm tra xem danh sách có rỗng hay không, rồi tạo một luồng mới. Trong luồng, nó lặp qua từng địa điểm, đảm bảo mỗi địa điểm có ID,
     * nếu chưa có thì tự tạo, sau đó chèn vào DB, và log số lượng đã lưu.
     * Nếu có lỗi, nó sẽ log ra thông báo lỗi.
     */
    private void saveToLocalDbAsync(List<Place> places) {
        if (places == null || places.isEmpty()) return;
        
        executorService.execute(() -> {
            try {
                int savedCount = 0;
                for (Place p : places) {
                    if (p.getId() == null || p.getId().trim().isEmpty()) {
                        p.setId("osm_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000));
                    }
                    placeDAO.insert(PlaceMapper.toEntity(p)).blockingAwait();
                    savedCount++;
                }
                Log.d(TAG, "Saved " + savedCount + " places to local DB");
            } catch (Exception e) {
                Log.e(TAG, "Error saving to local DB: " + e.getMessage());
            }
        });
    }
    
    /**
     * xóa các mục cache đã hết hạn. Nó lấy thời gian hiện tại, sau đó lặp qua tất cả các mục cache.
     * Nếu thời gian sống của một mục đã vượt quá TTL, thì mục đó sẽ bị xóa khỏi bộ nhớ.
     * Mỗi lần xóa, nó log ra khóa của mục đã được loại bỏ, giúp bạn theo dõi việc dọn dẹp cache.
     */
    private void cleanExpiredCache() {
        long currentTime = System.currentTimeMillis();
        memoryCache.entrySet().removeIf(entry -> {
            CachedData data = entry.getValue();
            boolean isExpired = (currentTime - data.timestamp) > CACHE_TTL_MS;
            if (isExpired) {
                Log.d(TAG, "Removing expired cache entry: " + entry.getKey());
            }
            return isExpired;
        });
    }
    
    /**
     * tìm mục cache dự phòng tốt nhất khi yêu cầu mạng bị lỗi.
     */
    private CachedData findBestFallbackCache(double lat, double lng) {
        CachedData bestFallback = null;
        double bestDistance = Double.MAX_VALUE;
        
        for (CachedData data : memoryCache.values()) {
            float[] distance = new float[1];
            android.location.Location.distanceBetween(
                lat, lng, data.latitude, data.longitude, distance);
            
            double distanceKm = distance[0] / 1000.0;
            if (distanceKm < bestDistance && distanceKm < 1.5) { // Within 1.5km
                bestDistance = distanceKm;
                bestFallback = data;
            }
        }
        
        return bestFallback;
    }

    /**
     * Đồng bộ và làm giàu dữ liệu cho Place (nếu cần).
     */
    public Place enrichPlaceData(Place p) {
        Log.d(TAG, "Enriching Place data: Place ID=" + p.getId() + ", Name=" + p.getName());
        
        if (p.getId() == null || p.getId().trim().isEmpty()) {
            Log.e(TAG, "Place ID is NULL! Generating new ID");
            p.setId("osm_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000));
        }

        // Initialize price range for filters (default to 0 if not set)
        if (p.getMinPrice() == 0) p.setMinPrice(0);
        if (p.getMaxPrice() == 0) p.setMaxPrice(0);
        
        List<Image> images = p.getImages();
        if (images == null) {
            images = new ArrayList<>();
            p.setImages(images);
        }

        if (images.isEmpty()) {
            // Fallback to static map if no images
            Image img = new Image();
            img.setImageValue(MapLinksApi.osmStaticMapBannerUrl(p.getLatitude(), p.getLongitude()));
            img.setType(Image.ImageType.BANNER);
            img.setSource(Image.ImageSource.URL);
            images.add(img);
        }
        
        return p;
    }

    
    /**
     * Hàm getStats() trả về thống kê số lượng mục trong cache, giúp bạn theo dõi kích thước bộ nhớ
     */
    public String getStats() {
        return "OverpassPlacesRepository{cacheSize=" + memoryCache.size() + "}";
    }
    


    /**
     *Chức năng của hàm này là chuyển đổi một danh sách các phần tử Overpass (từ phản hồi API) thành danh sách các đối tượng Place (điểm quan tâm).
     * Nó lặp qua từng phần tử, dùng OverpassMapper để chuyển sang Place.
     * Nếu hợp lệ, nó tính khoảng cách, đảm bảo ID, và trộn dữ liệu cục bộ (như đánh giá, số review) để tránh bị ghi đè.
     * Sau khi xử lý xong, nó sắp xếp danh sách theo khoảng cách tăng dần và trả về danh sách cuối.
     */
    private List<Place> convertToPoiList(List<OverpassElement> elements, double userLat, double userLng, Place.PlaceType defaultType) {
        List<Place> list = new ArrayList<>();
        if (elements == null) return list;

        Log.d(TAG, "=== CONVERTING POI LIST (OPTIMIZED) ===");
        
        // 1. TỐI ƯU: Lấy toàn bộ dữ liệu Local 1 lần duy nhất
        Map<String, Place> localDataMap = new HashMap<>();
        try {
            // Lấy dữ liệu từ DAO (Single<List<PlaceEntity>>) và convert sang List<Place>
            List<PlaceEntity> entities = placeDAO.getAll().blockingGet();
            if (entities != null) {
                for (PlaceEntity entity : entities) {
                    Place domainPlace = PlaceMapper.toDomain(entity);
                    if (domainPlace != null && domainPlace.getPlaceId() != null) {
                        localDataMap.put(domainPlace.getPlaceId(), domainPlace);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error pre-loading local data", e);
        }

        for (int i = 0; i < elements.size(); i++) {
            OverpassElement element = elements.get(i);
            try {
                Place poi = OverpassMapper.fromOverpassElement(element);
                if (poi != null && poi.getType() != Place.PlaceType.UNKNOWN) {
                    poi.calculateDistance(userLat, userLng);
                    
                    if (poi.getId() == null || poi.getId().isEmpty()) {
                        poi.setId("osm_gen_" + element.getId());
                    }

                    // 2. TỐI ƯU: Tra cứu trong Map (O(1)) thay vì gọi DB (O(N))
                    Place localPlace = localDataMap.get(poi.getId());
                    if (localPlace != null) {
                        poi.setRating(localPlace.getRating());
                        poi.setTotalReviews(localPlace.getTotalReviews());
                        // Đồng bộ thêm các trường quan trọng khác nếu cần
                    }

                    list.add(poi);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error converting POI " + i, e);
            }
        }
        
        list.sort((a, b) -> Double.compare(a.getDistance(), b.getDistance()));
        return list;
    }

}
