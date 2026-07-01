package com.example.studentfood.utils;

import android.content.Context;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.widget.ImageView;

import com.example.studentfood.R;
import com.example.studentfood.data.repository.WeatherResponse;

/**
 * WeatherMapper - Class chung cho logic weather mapping
 * Dùng cho Activity và Component, tránh duplicate logic
 */
public class WeatherMapper {

    /**
     * Map weather response sang WeatherData
     */
    public static WeatherData mapWeatherResponse(WeatherResponse data, Context context, boolean isNight) {
        // fallback sớm
        if (data == null || data.main == null) {
            return getDefaultWeatherData(context, isNight);
        }

        WeatherData result = new WeatherData();

        // ===== 1. Temperature =====
        float temp = data.main.temp;

        // ===== 2. City =====
        String cityName = data.name;

        boolean invalidApiName = cityName == null
                || cityName.trim().isEmpty()
                || cityName.equalsIgnoreCase("Globe")
                || cityName.equalsIgnoreCase("Unknown");

        if (invalidApiName && data.coord != null) {
            String geocodedName = GeocodingHelper.getProvinceSafe(
                    context,
                    data.coord.lat,
                    data.coord.lon
            );

            if (geocodedName != null && !geocodedName.trim().isEmpty()) {
                cityName = geocodedName;
            }
        }

        result.cityName = translateCityName(cityName);

        // Cuối cùng mới chạy qua hàm dịch/chuẩn hóa
        result.cityName = translateCityName(cityName);

        // ===== 3. Weather info =====
        String weatherMain = "Unknown";
        String weatherDesc = "Unknown";

        if (data.weather != null && data.weather.length > 0 && data.weather[0] != null) {
            if (data.weather[0].main != null) {
                weatherMain = data.weather[0].main;
            }
            if (data.weather[0].description != null) {
                weatherDesc = data.weather[0].description;
            }
        }

        result.weatherDescription = weatherDesc;

        // ===== 4. NEW: Xác định thời gian chính xác dựa trên sunrise/sunset =====
        String timePeriod = getTimePeriod(data);
        boolean isNightAccurate = "NIGHT".equals(timePeriod);

        // Log để debug logic mới
        android.util.Log.d("WeatherMapper", "Time period detected: " + timePeriod + ", isNight: " + isNightAccurate);

        // ===== 5. Mapping UI =====
        mapWeatherConditions(result, weatherMain, weatherDesc, temp, isNightAccurate);

        // ===== 6. Colors =====
        setWeatherColors(context, result, isNightAccurate, weatherMain, temp);

        // ===== 7. Food suggestion =====
        setFoodSuggestion(result, temp, weatherMain, isNightAccurate);

        return result;
    }

    /**
     * Xác định thời gian trong ngày dựa trên sunrise/sunset
     * Hoạt động chính xác cho mọi quốc gia, không phụ thuộc vào mùa
     */
    private static String getTimePeriod(WeatherResponse weatherResponse) {
        // Fallback: nếu không có sunrise/sunset, dùng logic đơn giản
        if (weatherResponse == null || weatherResponse.sys == null) {
            android.util.Log.d("WeatherMapper", "Using fallback - weatherResponse or sys is null");
            return getTimePeriodFallback();
        }

        long currentTime = weatherResponse.dt * 1000L; // Convert to milliseconds
        long sunriseTime = weatherResponse.sys.sunrise * 1000L;
        long sunsetTime = weatherResponse.sys.sunset * 1000L;

        android.util.Log.d("WeatherMapper", String.format("Time data - current: %d, sunrise: %d, sunset: %d",
            currentTime, sunriseTime, sunsetTime));

        // Nếu dữ liệu không hợp lệ, dùng fallback
        if (sunriseTime <= 0 || sunsetTime <= 0 || currentTime <= 0) {
            android.util.Log.d("WeatherMapper", "Using fallback - invalid time data");
            return getTimePeriodFallback();
        }

        // Tính toán các mốc thời gian
        long morningEnd = sunriseTime + (3 * 60 * 60 * 1000L); // 3 giờ sau sunrise
        long eveningStart = sunsetTime - (2 * 60 * 60 * 1000L); // 2 giờ trước sunset
        long nightStart = sunsetTime + (2 * 60 * 60 * 1000L); // 2 giờ sau sunset

        android.util.Log.d("WeatherMapper", String.format("Time periods - morningEnd: %d, eveningStart: %d, nightStart: %d",
            morningEnd, eveningStart, nightStart));

        // Xác định thời gian trong ngày
        String period;
        if (currentTime >= sunriseTime && currentTime < morningEnd) {
            period = "MORNING";
        } else if (currentTime >= morningEnd && currentTime < eveningStart) {
            period = "DAY";
        } else if (currentTime >= eveningStart && currentTime < sunsetTime) {
            period = "EVENING"; // Buổi tối sớm (trước và ngay sau sunset)
        } else if (currentTime >= sunsetTime && currentTime < nightStart) {
            period = "EVENING"; // Vẫn là buổi tối sớm (2 giờ sau sunset)
        } else {
            period = "NIGHT"; // Ban đêm muộn (sau 2 giờ sau sunset)
        }

        android.util.Log.d("WeatherMapper", "Detected time period: " + period);
        return period;
    }

    /**
     * Fallback logic khi không có sunrise/sunset data
     * Dùng giờ cục bộ với logic đơn giản
     */
    private static String getTimePeriodFallback() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        int hourOfDay = calendar.get(java.util.Calendar.HOUR_OF_DAY);

        if (hourOfDay >= 5 && hourOfDay < 8) {
            return "MORNING";
        } else if (hourOfDay >= 8 && hourOfDay < 17) {
            return "DAY";
        } else if (hourOfDay >= 17 && hourOfDay < 22) {
            return "EVENING"; // 17:00-21:59 là buổi tối
        } else {
            return "NIGHT"; // 22:00-4:59 là ban đêm
        }
    }

    /**
     * Kiểm tra có phải là ban đêm không (dùng cho UI theme)
     * Chỉ return true cho NIGHT, không phải EVENING
     */
    private static boolean isNightTime(WeatherResponse weatherResponse) {
        String timePeriod = getTimePeriod(weatherResponse);
        return "NIGHT".equals(timePeriod);
    }

    /**
     * Kiểm tra có phải là buổi tối không (EVENING)
     * Dùng cho các UI cần theme buổi tối nhưng chưa phải đêm
     */
    public static boolean isCurrentlyEvening(WeatherResponse weatherResponse) {
        String timePeriod = getTimePeriod(weatherResponse);
        return "EVENING".equals(timePeriod);
    }

    /**
     * Public method để lấy time period hiện tại
     * Dùng cho các component khác cần custom UI theo thời gian
     */
    public static String getCurrentTimePeriod(WeatherResponse weatherResponse) {
        return getTimePeriod(weatherResponse);
    }

    /**
     * Public method để kiểm tra ban đêm
     * Dùng cho các component khác cần theme night/day
     */
    public static boolean isCurrentlyNight(WeatherResponse weatherResponse) {
        return isNightTime(weatherResponse);
    }

    /**
     * Test method để verify logic với sample data
     * Chỉ dùng cho debugging, xóa khi production
     */
    public static void testTimePeriodLogic() {
        // ... giữ nguyên hoặc xóa nếu không cần thiết
    }


    /**
     * Ánh xạ điều kiện thời tiết thành dữ liệu UI
     */
    private static void mapWeatherConditions(WeatherData result, String weatherMain, String weatherDesc, float temp, boolean isNight) {
        //Chuyển từ chuỗi String -> enum = fromString()
        WeatherType type = WeatherType.fromString(weatherMain);
        switch (type) {
            case CLEAR:
                if (!isNight) {
                    result.weatherIcon = R.drawable.ic_weather_sun;
                    result.animationType = WeatherData.AnimationType.SUN;
                    result.shouldAnimate = true;
                    if (temp <= 20) {
                        result.backgroundResource = R.drawable.bg_weather_cloud;
                        result.weatherDescription = "Trời trong, se lạnh";
                    } else if (temp <= 32) {
                        result.backgroundResource = R.drawable.bg_weather_sunny;
                        result.weatherDescription = "Trời quang";
                    } else {
                        result.backgroundResource = R.drawable.bg_weather_sunny;
                        result.weatherDescription = (temp >= 36) ? "Nắng gắt" : "Trời nắng đẹp";
                    }
                } else {
                    result.weatherIcon = R.drawable.ic_weather_moon;
                    result.backgroundResource = R.drawable.bg_weather_night;
                    result.animationType = WeatherData.AnimationType.NONE;
                    result.shouldAnimate = false;
                    if (temp <= 10) result.weatherDescription = "Đêm rét buốt";
                    else if (temp <= 20) result.weatherDescription = "Đêm se lạnh";
                    else result.weatherDescription = "Đêm quang";
                }
                break;

            case CLOUDS:
                result.weatherIcon = R.drawable.ic_weather_cloud;
                result.backgroundResource = R.drawable.bg_weather_cloud;
                result.animationType = WeatherData.AnimationType.CLOUD;
                result.shouldAnimate = true;
                if (!isNight) {
                    if (temp <= 20) result.weatherDescription = "Nhiều mây, trời lạnh";
                    else if (temp <= 30) result.weatherDescription = "Trời nhiều mây";
                    else result.weatherDescription = "Nhiều mây, oi bức";
                } else {
                    result.weatherIcon = R.drawable.ic_weather_cloud_night;
                    result.backgroundResource = R.drawable.bg_weather_night;
                    result.weatherDescription = (temp <= 20) ? "Đêm nhiều mây, lạnh" : "Đêm nhiều mây";
                }
                break;

            case RAIN:
            case DRIZZLE:
                result.weatherIcon = R.drawable.ic_weather_rain;
                result.animationType = WeatherData.AnimationType.RAIN;
                result.shouldAnimate = true;
                if (isNight) {
                    result.weatherIcon = R.drawable.ic_weather_rain_night;
                    result.backgroundResource = R.drawable.bg_weather_night;
                    result.weatherDescription = (temp <= 20) ? "Đêm mưa lạnh" : "Đêm mưa";
                } else {
                    result.backgroundResource = R.drawable.bg_weather_rain;
                    if (temp >= 30) result.weatherDescription = "Mưa nhưng vẫn oi bức";
                    else if (temp <= 20) result.weatherDescription = "Trời mưa lạnh";
                    else result.weatherDescription = (type == WeatherType.RAIN) ? "Trời đang mưa" : "Mưa phùn nhẹ";
                }
                break;

            case THUNDERSTORM:
                result.weatherIcon = R.drawable.ic_weather_storm;
                result.animationType = WeatherData.AnimationType.STORM;
                result.shouldAnimate = true;
                if (isNight) {
                    result.weatherIcon = R.drawable.ic_weather_storm_night;
                    result.backgroundResource = R.drawable.bg_weather_night;
                    result.weatherDescription = (temp <= 20) ? "Đêm dông lạnh" : "Đêm dông sét";
                } else {
                    result.backgroundResource = R.drawable.bg_weather_storm;
                    if (temp >= 30) result.weatherDescription = "Dông nóng oi bức";
                    else if (temp <= 20) result.weatherDescription = "Dông lạnh";
                    else result.weatherDescription = "Dông sét";
                }
                break;

            case MIST:
            case SMOKE:
            case HAZE:
            case DUST:
            case FOG:
                result.weatherIcon = R.drawable.ic_weather_fog;
                result.animationType = WeatherData.AnimationType.FOG;
                result.shouldAnimate = true;
                if (isNight) {
                    result.weatherIcon = R.drawable.ic_weather_fog_night;
                    result.backgroundResource = R.drawable.bg_weather_night;
                    result.weatherDescription = (temp <= 20) ? "Đêm sương mù lạnh" : "Đêm sương mù";
                } else {
                    result.backgroundResource = R.drawable.bg_weather_fog;
                    switch (type) {
                        case MIST: result.weatherDescription = "Sương nhẹ"; break;
                        case HAZE: result.weatherDescription = "Không khí mờ"; break;
                        case FOG: result.weatherDescription = "Sương mù dày"; break;
                        case SMOKE: result.weatherDescription = "Khói mù không khí"; break;
                        case DUST: result.weatherDescription = "Bụi mù ngoài trời"; break;
                        default: result.weatherDescription = "Sương mù"; break;
                    }
                }
                break;

            case SNOW:
                result.weatherIcon = R.drawable.ic_weather_snow;
                result.animationType = WeatherData.AnimationType.SNOW;
                result.shouldAnimate = true;
                if (isNight) {
                    result.weatherIcon = R.drawable.ic_weather_moon;
                    result.backgroundResource = R.drawable.bg_weather_night;
                    if (temp <= 0) result.weatherDescription = "Đêm tuyết rơi buốt giá";
                    else if (temp <= 5) result.weatherDescription = "Đêm tuyết lạnh";
                    else result.weatherDescription = "Đêm lạnh có tuyết";
                } else {
                    result.backgroundResource = R.drawable.bg_weather_snow;
                    if (temp <= 0) result.weatherDescription = "Tuyết rơi buốt giá";
                    else if (temp <= 5) result.weatherDescription = "Tuyết rơi lạnh giá";
                    else if (temp <= 10) result.weatherDescription = "Tuyết rơi nhẹ";
                    else result.weatherDescription = "Hiếm gặp tuyết rơi";
                }
                break;

            default:
                if (isNight) {
                    result.weatherIcon = R.drawable.ic_weather_moon;
                    result.backgroundResource = R.drawable.bg_weather_night;
                    result.animationType = WeatherData.AnimationType.NONE;
                    result.shouldAnimate = false;
                    if (temp <= 10) result.weatherDescription = "Đêm rét buốt";
                    else if (temp <= 18) result.weatherDescription = "Đêm lạnh";
                    else if (temp <= 28) result.weatherDescription = "Đêm se lạnh";
                    else result.weatherDescription = "Đêm oi bức";
                } else {
                    result.weatherIcon = R.drawable.ic_weather_cloud;
                    result.backgroundResource = R.drawable.bg_weather_cloud;
                    result.animationType = WeatherData.AnimationType.CLOUD;
                    result.shouldAnimate = true;
                    if (temp <= 20) result.weatherDescription = "Thời tiết hơi lạnh";
                    else if (temp <= 32) result.weatherDescription = "Thời tiết dễ chịu";
                    else result.weatherDescription = "Thời tiết oi bức";
                }
                break;
        }
    }

    /**
     * Gợi ý món ăn dựa trên thời tiết và nhiệt độ
     */
    private static void setFoodSuggestion(WeatherData result, float temp, String weatherMain, boolean isNight) {
        WeatherType type = WeatherType.fromString(weatherMain);
        String suggestion = "Bấm xem chi tiết >";

        switch (type) {
            case CLEAR:
                if (!isNight) {
                    if (temp >= 35) suggestion = "Nắng gắt, làm ly nước ép mát lạnh nhé!";
                    else if (temp >= 30) suggestion = "Trời nóng, đi ăn kem thôi! >";
                    else if (temp <= 20) suggestion = "Trời se lạnh, bánh mì nướng là nhất! >";
                    else suggestion = "Trời đẹp, đi cà phê tán gẫu thôi! >";
                } else {
                    if (temp <= 18) suggestion = "Đêm lạnh, làm bát cháo hay súp nóng nhé! >";
                    else suggestion = "Đêm thanh bình, đi ăn vặt chút gì không? >";
                }
                break;

            case CLOUDS:
                if (temp >= 30) suggestion = "Trời oi bức, uống gì đó thật mát nhé! >";
                else if (temp <= 22) suggestion = "Trời mát lạnh, một tách trà nóng là tuyệt nhất! >";
                else suggestion = "Trời mát, trà quế hay cafe trứng nhé? >";
                break;

            case RAIN:
            case DRIZZLE:
                suggestion = "Trời mưa, làm nồi lẩu hoặc mì cay là số 1! >";
                break;

            case THUNDERSTORM:
                suggestion = "Trời dông bão, đặt cơm gà về nhà ăn cho an toàn nhé! >";
                break;

            case MIST:
            case HAZE:
            case FOG:
                suggestion = "Trời sương mù, thưởng thức tách cafe ấm nóng nhé! >";
                break;

            case SNOW:
                suggestion = "Trời tuyết lạnh, ăn đồ nướng thì còn gì bằng! >";
                break;

            default:
                if (temp >= 32) suggestion = "Trời nóng, giải nhiệt bằng trà trái cây nhé! >";
                else if (temp <= 18) suggestion = "Trời lạnh, ăn món gì nóng hổi thôi! >";
                else suggestion = "Bấm xem gợi ý món ngon hôm nay >";
                break;
        }
        result.foodSuggestion = suggestion;
    }

    /**
     * Cài đặt màu sắc thời tiết tối giản:
     * - Ban ngày (Day): Đen-Xám (trừ Storm)
     * - Ban đêm (Night) & Storm: Trắng-Xám
     */
    private static void setWeatherColors(Context context, WeatherData result, boolean isNight, String weatherMain, float temp) {

        if (context == null) return;

        // Xác định xem có phải là điều kiện cần dùng Light Theme không (Ban đêm HOẶC Bão)
        boolean isLightThemeRequired = isNight || "Thunderstorm".equalsIgnoreCase(weatherMain);

        if (isLightThemeRequired) {
            // ⚪ LIGHT THEME (Cho Ban đêm & Storm)
            result.textColor = context.getColor(R.color.weather_light_text);
            result.subTextColor = context.getColor(R.color.weather_light_subtext);
            result.dividerColor = context.getColor(R.color.weather_light_divider);

            // Nút bấm "ký sinh" vào màu sắc của Header
            result.buttonBackground = result.backgroundResource; 
            result.buttonTextColor = result.textColor; 
        } else {
            // ⚫ DARK THEME (Cho mọi thời tiết Ban ngày khác)
            result.textColor = context.getColor(R.color.weather_day_text);
            result.subTextColor = context.getColor(R.color.weather_day_subtext);
            result.dividerColor = context.getColor(R.color.weather_day_divider);

            // Nút bấm "ký sinh" vào màu sắc của Header
            result.buttonBackground = result.backgroundResource;
            result.buttonTextColor = result.textColor;
        }
    }

    /**
     * Lấy dữ liệu thời tiết mặc định khi API lỗi
     */
    private static WeatherData getDefaultWeatherData(Context context, boolean isNight) {

        WeatherData result = new WeatherData();

        result.cityName = "Hà Nội";
        result.weatherDescription = "Không có dữ liệu";

        result.weatherIcon = R.drawable.ic_weather_cloud;

        result.backgroundResource = isNight
                ? R.drawable.bg_weather_night
                : R.drawable.bg_weather_cloud;

        result.foodLabel = "Gợi ý món ăn";
        result.foodSuggestion = "Bấm xem chi tiết";

        result.animationType = WeatherData.AnimationType.NONE;
        result.shouldAnimate = false;

        // ✅ SAFE FALLBACK VALUES
        setWeatherColors(context, result, isNight, "Unknown", 25f);

        return result;
    }

    /**
     * Áp dụng animation thời tiết vào ImageView
     */
    public static ObjectAnimator applyAnimation(ImageView imageView, WeatherData.AnimationType type, ObjectAnimator currentAnimator) {

        if (imageView == null) return null;

        if (currentAnimator != null) {
            currentAnimator.cancel();
            currentAnimator.removeAllListeners();
            currentAnimator.removeAllUpdateListeners();
        }

        resetWeatherIcon(imageView);

        if (type == null || type == WeatherData.AnimationType.NONE) {
            return null;
        }

        if (imageView.getWidth() == 0 || imageView.getHeight() == 0) {
            imageView.post(() -> applyAnimation(imageView, type, null));
            return null;
        }

        imageView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        switch (type) {

            // ☀️ SUN
            case SUN:

                imageView.setPivotX(imageView.getWidth() / 2f);
                imageView.setPivotY(imageView.getHeight() / 2f);

                currentAnimator = ObjectAnimator.ofFloat(imageView, "rotation", 0f, 360f);
                currentAnimator.setDuration(6000);
                currentAnimator.setRepeatCount(ValueAnimator.INFINITE);
                currentAnimator.setInterpolator(new android.view.animation.LinearInterpolator());

                break;

            // ☁️ CLOUD
            case CLOUD:

                currentAnimator = ObjectAnimator.ofFloat(imageView, "translationX", -12f, 12f);
                currentAnimator.setDuration(6000); // chậm hơn để giống mây
                currentAnimator.setRepeatMode(ValueAnimator.REVERSE);
                currentAnimator.setRepeatCount(ValueAnimator.INFINITE);
                currentAnimator.setInterpolator(new android.view.animation.LinearInterpolator());

                imageView.setAlpha(0.92f);

                break;

            // 🌧️ RAIN
            case RAIN:

                currentAnimator = ObjectAnimator.ofFloat(imageView, "translationY", -8f, 8f);
                currentAnimator.setDuration(1400); // nhanh hơn (trước 2000)
                currentAnimator.setRepeatMode(ValueAnimator.REVERSE);
                currentAnimator.setRepeatCount(ValueAnimator.INFINITE);
                currentAnimator.setInterpolator(new android.view.animation.LinearInterpolator());

                break;

            // ❄️ SNOW (chậm + nhẹ)
            case SNOW:
                currentAnimator = ObjectAnimator.ofFloat(imageView, "translationY", -14f, 14f);
                currentAnimator.setDuration(2500);
                currentAnimator.setRepeatMode(ValueAnimator.REVERSE);
                currentAnimator.setRepeatCount(ValueAnimator.INFINITE);
                break;

            // 🌫️ FOG (trôi mờ)
            case FOG:
                currentAnimator = ObjectAnimator.ofFloat(imageView, "translationX", -10f, 10f);
                currentAnimator.setDuration(6000);
                currentAnimator.setRepeatMode(ValueAnimator.REVERSE);
                currentAnimator.setRepeatCount(ValueAnimator.INFINITE);

                imageView.setAlpha(0.7f);
                break;

            // ⛈️ STORM (flash + shake)
            case STORM:

                currentAnimator = ObjectAnimator.ofFloat(imageView, "translationX", -6f, 6f);
                currentAnimator.setDuration(300);
                currentAnimator.setRepeatCount(ValueAnimator.INFINITE); // ⬅️ chạy mãi
                currentAnimator.setRepeatMode(ValueAnimator.REVERSE);

                imageView.setAlpha(0.7f);

                break;

            default:
                return null;
        }

        if (currentAnimator != null) {
            currentAnimator.start();
        }

        return currentAnimator;
    }

    /**
     * Việt hóa tên tỉnh thành Việt Nam
     */
    public static String translateCityName(String englishName) {
        if (englishName == null || englishName.trim().isEmpty()) {
            return "Vị trí hiện tại";
        }

        String key = normalizeCity(englishName);

        String vnName = WeatherData.CITY_MAP.get(key);
        if (vnName != null) {
            return vnName;
        }

        // Nếu không map được nhưng là chuỗi kiểu English province -> bỏ hậu tố xấu
        String cleaned = englishName
                .replace("Province", "")
                .replace("province", "")
                .replace("City", "")
                .replace("city", "")
                .trim();

        return toTitleCase(cleaned);
    }
    private static String toTitleCase(String input) {
        String[] words = input.toLowerCase().split(" ");
        StringBuilder sb = new StringBuilder();

        for (String w : words) {
            if (w.length() == 0) continue;
            sb.append(Character.toUpperCase(w.charAt(0)))
                    .append(w.substring(1))
                    .append(" ");
        }

        return sb.toString().trim();
    }
    private static String normalizeCity(String city) {
        if (city == null) return "";

        city = city.toLowerCase().trim();

        city = city.replace("province of", "");
        city = city.replace("province", "");
        city = city.replace("city", "");
        city = city.replace("tinh", "");
        city = city.replace("thanh pho", "");
        city = city.replace(", vn", "");
        city = city.replace(",", "");
        city = city.replace("-", " ");
        city = city.replaceAll("\\s+", " ").trim();

        return city;
    }
    /**
     * Dừng animation hiện tại
     */
    public static void stopAnimation(ObjectAnimator currentAnimator) {
        if (currentAnimator != null) {
            currentAnimator.cancel();
            currentAnimator.removeAllListeners();
            currentAnimator.removeAllUpdateListeners();
        }
    }

    public static void resetWeatherIcon(ImageView imageView) {
        if (imageView == null) return;
        imageView.animate().cancel();
        imageView.clearAnimation();
        imageView.setLayerType(View.LAYER_TYPE_NONE, null);
        imageView.setRotation(0f);
        imageView.setScaleX(1f);
        imageView.setScaleY(1f);
        imageView.setTranslationX(0f);
        imageView.setTranslationY(0f);
        imageView.setAlpha(1f);
    }
}
