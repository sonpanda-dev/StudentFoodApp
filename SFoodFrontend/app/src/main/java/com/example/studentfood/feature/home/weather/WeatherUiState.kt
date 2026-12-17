package com.example.studentfood.feature.home.weather

/**
 * UI State chứa toàn bộ thông tin hiển thị thời tiết trên giao diện
 */
class WeatherUiState {
    var isLoading: Boolean = false // Quản lý trạng thái Shimmer/Loading

    var cityName: String? = null
    var weatherDescription: String? = null
    var weatherIcon: Int = 0
    var backgroundResource: Int = 0
    var foodSuggestion: String? = null
    var foodLabel: String? = null

    var textColor: Int = 0
    var subTextColor: Int = 0
    var dividerColor: Int = 0
    var iconTintColor: Int = 0
    var buttonBackground: Int = 0
    var buttonColor: Int = 0
    var buttonTextColor: Int = 0

    var animationType: AnimationType? = null
    var shouldAnimate: Boolean = false

    enum class AnimationType {
        SUN, CLOUD, RAIN, SNOW, FOG, STORM, NONE
    }

    companion object {
        val CITY_MAP: MutableMap<String?, String?> = HashMap<String?, String?>()

        init {
            CITY_MAP.put("hanoi", "Hà Nội")
            CITY_MAP.put("ha noi", "Hà Nội")
            CITY_MAP.put("ha noi city", "Hà Nội")
            CITY_MAP.put("hanoi city", "Hà Nội")
            CITY_MAP.put("ha dong", "Hà Nội")
            CITY_MAP.put("hau duong", "Hà Nội")

            CITY_MAP.put("ho chi minh", "TP. Hồ Chí Minh")
            CITY_MAP.put("ho chi minh city", "TP. Hồ Chí Minh")
            CITY_MAP.put("hcm", "TP. Hồ Chí Minh")
            CITY_MAP.put("saigon", "TP. Hồ Chí Minh")
            CITY_MAP.put("sai gon", "TP. Hồ Chí Minh")

            CITY_MAP.put("da nang", "Đà Nẵng")
            CITY_MAP.put("thanh pho gja nang", "Đà Nẵng")
            CITY_MAP.put("thanh pho da nang", "Đà Nẵng")
            CITY_MAP.put("da nang city", "Đà Nẵng")

            CITY_MAP.put("haiphong", "Hải Phòng")
            CITY_MAP.put("hai phong", "Hải Phòng")
            CITY_MAP.put("hai phong city", "Hải Phòng")

            CITY_MAP.put("can tho", "Cần Thơ")
            CITY_MAP.put("can tho city", "Cần Thơ")

            CITY_MAP.put("ha giang", "Hà Giang")
            CITY_MAP.put("ha giang province", "Hà Giang")
            CITY_MAP.put("tinh ha giang", "Hà Giang")

            CITY_MAP.put("cao bang", "Cao Bằng")
            CITY_MAP.put("bac kan", "Bắc Kạn")
            CITY_MAP.put("tuyen quang", "Tuyên Quang")
            CITY_MAP.put("lao cai", "Lào Cai")
            CITY_MAP.put("yen bai", "Yên Bái")
            CITY_MAP.put("thai nguyen", "Thái Nguyên")
            CITY_MAP.put("lang son", "Lạng Sơn")
            CITY_MAP.put("quang ninh", "Quảng Ninh")
            CITY_MAP.put("quang ninh province", "Quảng Ninh")
            CITY_MAP.put("bac giang", "Bắc Giang")
            CITY_MAP.put("phu tho", "Phú Thọ")
            CITY_MAP.put("vinh phuc", "Vĩnh Phúc")
            CITY_MAP.put("bac ninh", "Bắc Ninh")
            CITY_MAP.put("hai duong", "Hải Dương")
            CITY_MAP.put("hung yen", "Hưng Yên")
            CITY_MAP.put("ha nam", "Hà Nam")
            CITY_MAP.put("nam dinh", "Nam Định")
            CITY_MAP.put("thai binh", "Thái Bình")
            CITY_MAP.put("ninh binh", "Ninh Bình")
            CITY_MAP.put("hoa binh", "Hòa Bình")
            CITY_MAP.put("son la", "Sơn La")
            CITY_MAP.put("dien bien", "Điện Biên")
            CITY_MAP.put("lai chau", "Lai Châu")
            CITY_MAP.put("thanh hoa", "Thanh Hóa")
            CITY_MAP.put("nghe an", "Nghệ An")
            CITY_MAP.put("ha tinh", "Hà Tĩnh")
            CITY_MAP.put("quang binh", "Quảng Bình")
            CITY_MAP.put("quang tri", "Quảng Trị")
            CITY_MAP.put("thua thien hue", "Thừa Thiên Huế")
            CITY_MAP.put("hue", "Huế")
            CITY_MAP.put("quang nam", "Quảng Nam")
            CITY_MAP.put("quang ngai", "Quảng Ngãi")
            CITY_MAP.put("binh dinh", "Bình Định")
            CITY_MAP.put("phu yen", "Phú Yên")
            CITY_MAP.put("khanh hoa", "Khánh Hòa")
            CITY_MAP.put("ninh thuan", "Ninh Thuận")
            CITY_MAP.put("binh thuan", "Bình Thuận")
            CITY_MAP.put("kon tum", "Kon Tum")
            CITY_MAP.put("gia lai", "Gia Lai")
            CITY_MAP.put("dak lak", "Đắk Lắk")
            CITY_MAP.put("dak nong", "Đắk Nông")
            CITY_MAP.put("lam dong", "Lâm Đồng")
            CITY_MAP.put("binh phuoc", "Bình Phước")
            CITY_MAP.put("binh duong", "Bình Dương")
            CITY_MAP.put("dong nai", "Đồng Nai")
            CITY_MAP.put("tay ninh", "Tây Ninh")
            CITY_MAP.put("ba ria vung tau", "Bà Rịa - Vũng Tàu")
            CITY_MAP.put("ba ria-vung tau", "Bà Rịa - Vũng Tàu")
            CITY_MAP.put("vung tau", "Vũng Tàu")
            CITY_MAP.put("long an", "Long An")
            CITY_MAP.put("tien giang", "Tiền Giang")
            CITY_MAP.put("ben tre", "Bến Tre")
            CITY_MAP.put("tra vinh", "Trà Vinh")
            CITY_MAP.put("vinh long", "Vĩnh Long")
            CITY_MAP.put("dong thap", "Đồng Tháp")
            CITY_MAP.put("an giang", "An Giang")
            CITY_MAP.put("kien giang", "Kiên Giang")
            CITY_MAP.put("hau giang", "Hậu Giang")
            CITY_MAP.put("soc trang", "Sóc Trăng")
            CITY_MAP.put("bac lieu", "Bạc Liêu")
            CITY_MAP.put("ca mau", "Cà Mau")
        }
    }
}