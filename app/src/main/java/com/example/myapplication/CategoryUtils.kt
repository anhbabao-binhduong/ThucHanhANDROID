package com.example.myapplication

import android.content.Context
import java.util.Locale

object CategoryUtils {

    // Nhóm key danh mục chi tiêu + thu nhập
    private enum class CatKey {
        RENT, ELECTRICITY, WATER, INTERNET,
        FOOD, SHOPPING, TRANSPORT, ENTERTAINMENT,
        HEALTH, EDUCATION, OTHER_INCOME, BUSINESS,
        INVESTMENT, SALARY, BONUS, OTHER
    }

    // --- 1. Map raw string → key chuẩn ---
    private fun resolveKey(context: Context, raw: String): CatKey {
        val c = raw.trim().lowercase(Locale.getDefault())

        // TỪ KHÓA CHI TIÊU
        return when {

            // Thuê nhà
            c.contains("thuê nhà") || c.contains("nhà cửa") ||
                    c.contains("rent") || c.contains("house") || c.contains("housing")
                -> CatKey.RENT

            // Điện
            c.contains("điện") || c.contains("power") ||
                    c.contains("electric") || c.contains("electricity")
                -> CatKey.ELECTRICITY

            // Nước
            c.contains("nước") || c.contains("water")
                -> CatKey.WATER

            // Internet - Điện thoại - Wifi
            c.contains("internet") || c.contains("wifi") ||
                    c.contains("điện thoại") || c.contains("mobile") ||
                    c.contains("phone")
                -> CatKey.INTERNET

            // Ăn uống
            c.contains("ăn uống") || c.contains("đồ ăn") ||
                    c.contains("thức ăn") || c.contains("food") ||
                    c.contains("dining")
                -> CatKey.FOOD

            // Mua sắm
            c.contains("mua sắm") || c.contains("shopping") ||
                    c.contains("purchase")
                -> CatKey.SHOPPING

            // Di chuyển - Xăng xe
            c.contains("di chuyển") || c.contains("giao thông") ||
                    c.contains("xăng") || c.contains("transport") ||
                    c.contains("commute")
                -> CatKey.TRANSPORT

            // Giải trí
            c.contains("giải trí") || c.contains("vui chơi") ||
                    c.contains("entertain") || c.contains("movies")
                -> CatKey.ENTERTAINMENT

            // Y tế
            c.contains("y tế") || c.contains("sức khỏe") ||
                    c.contains("health") || c.contains("medical")
                -> CatKey.HEALTH

            // Giáo dục
            c.contains("giáo dục") || c.contains("học tập") ||
                    c.contains("education") || c.contains("study")
                -> CatKey.EDUCATION

            // --- Income ---
            c.contains("lương") || c.contains("salary") || c.contains("wage")
                -> CatKey.SALARY

            c.contains("thưởng") || c.contains("bonus") || c.contains("reward")
                -> CatKey.BONUS

            c.contains("đầu tư") || c.contains("investment") || c.contains("invest")
                -> CatKey.INVESTMENT

            c.contains("kinh doanh") || c.contains("business")
                -> CatKey.BUSINESS

            c.contains("thu nhập khác") ||
                    c.contains("other income") ||
                    c.contains("freelance") ||
                    c.contains("side income")
                -> CatKey.OTHER_INCOME

            else -> CatKey.OTHER
        }
    }

    // --- 2. Tên hiển thị theo language ---
    fun getDisplayName(context: Context, raw: String): String {
        return when (resolveKey(context, raw)) {

            CatKey.RENT             -> context.getString(R.string.cat_rent)
            CatKey.ELECTRICITY      -> context.getString(R.string.cat_electricity)
            CatKey.WATER            -> context.getString(R.string.cat_water)
            CatKey.INTERNET         -> context.getString(R.string.cat_internet)

            CatKey.FOOD             -> context.getString(R.string.cat_food)
            CatKey.SHOPPING         -> context.getString(R.string.cat_shopping)
            CatKey.TRANSPORT        -> context.getString(R.string.cat_transport)
            CatKey.ENTERTAINMENT    -> context.getString(R.string.cat_entertainment)
            CatKey.HEALTH           -> context.getString(R.string.cat_health)
            CatKey.EDUCATION        -> context.getString(R.string.cat_education)

            CatKey.SALARY           -> context.getString(R.string.cat_salary)
            CatKey.BONUS            -> context.getString(R.string.cat_bonus)
            CatKey.INVESTMENT       -> context.getString(R.string.cat_investment)
            CatKey.BUSINESS         -> context.getString(R.string.cat_business)
            CatKey.OTHER_INCOME     -> context.getString(R.string.cat_other_income)

            CatKey.OTHER            -> raw
        }
    }

    // --- 3. Icon drawable ---
    fun getIconRes(context: Context, raw: String): Int {
        return when (resolveKey(context, raw)) {

            CatKey.RENT             -> R.drawable.ic_home
            CatKey.ELECTRICITY      -> R.drawable.ic_electric
            CatKey.WATER            -> R.drawable.ic_water
            CatKey.INTERNET         -> R.drawable.ic_wifi

            CatKey.FOOD             -> R.drawable.ic_food
            CatKey.SHOPPING         -> R.drawable.ic_shopping
            CatKey.TRANSPORT        -> R.drawable.ic_transport
            CatKey.ENTERTAINMENT    -> R.drawable.ic_entertain
            CatKey.HEALTH           -> R.drawable.ic_health
            CatKey.EDUCATION        -> R.drawable.learning

            // Income icons
            CatKey.SALARY           -> R.drawable.ic_salary
            CatKey.BONUS            -> R.drawable.ic_bonus
            CatKey.INVESTMENT       -> R.drawable.ic_investment
            CatKey.BUSINESS         -> R.drawable.ic_business
            CatKey.OTHER_INCOME     -> R.drawable.ic_other

            else                    -> R.drawable.more
        }
    }
}
