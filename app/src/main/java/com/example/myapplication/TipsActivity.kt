package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

class TipsActivity : BaseActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TipsAdapter
    private lateinit var chipGroup: ChipGroup
    private lateinit var fabRandom: FloatingActionButton
    private var allTips: List<Tip> = emptyList()
    private var currentCategory = "all" // id cố định
    private var favoriteTips = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tips)


        // Views
        chipGroup = findViewById(R.id.chipGroupCategories)
        recyclerView = findViewById(R.id.recyclerViewTips)
        fabRandom = findViewById(R.id.fabRandomTip)
        recyclerView.layoutManager = LinearLayoutManager(this)

        loadFavorites()
        allTips = loadTipsData()

        adapter = TipsAdapter(
            allTips,
            favoriteTips,
            onFavoriteClick = { tip -> toggleFavorite(tip) },
            onTipClick = { tip -> showTipDetail(tip) }
        )
        recyclerView.adapter = adapter

        setupCategoryFilter()
        fabRandom.setOnClickListener { showRandomTip() }
        setupBottomNavigation()

        // Áp text theo ngôn ngữ hiện tại
        applyLanguage()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    /** i18n cho màn Mẹo chi tiêu – DÙNG strings.xml, không còn LanguageManager */
    /** i18n cho màn Mẹo chi tiêu – dùng strings.xml, không override gì cả */
    private fun applyLanguage() {
        // Title toolbar
        supportActionBar?.title = getString(R.string.tips_title)

        // Render lại chip theo ngôn ngữ, ID category vẫn giữ nguyên
        chipGroup.removeAllViews()
        val cats = listOf(
            "all"      to getString(R.string.cat_all),
            "daily"    to getString(R.string.cat_daily),
            "food"     to getString(R.string.cat_food),
            "bills"    to getString(R.string.cat_bills),
            "shopping" to getString(R.string.cat_shopping),
            "savings"  to getString(R.string.cat_savings),
            "fav"      to getString(R.string.cat_favorites)
        )

        cats.forEach { (id, label) ->
            val chip = layoutInflater.inflate(
                R.layout.item_category_chip,
                chipGroup,
                false
            ) as Chip
            chip.text = label
            chip.isChecked = (id == currentCategory)
            chip.setOnClickListener {
                currentCategory = id
                filterTipsById(id)
            }
            chipGroup.addView(chip)
        }
    }


    private fun setupCategoryFilter() {
        // Lần đầu gọi applyLanguage() đã render chip & tự filter theo currentCategory
        filterTipsById(currentCategory)
    }

    private fun filterTipsById(catId: String) {
        val filtered = when (catId) {
            "all" -> allTips
            "fav" -> allTips.filter { favoriteTips.contains(it.id) }
            else  -> allTips.filter { it.categoryId == catId }
        }
        adapter.updateTips(filtered)

        if (catId == "fav" && filtered.isEmpty()) {
            Toast.makeText(this, getString(R.string.tips_no_fav), Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleFavorite(tip: Tip) {
        if (favoriteTips.contains(tip.id)) {
            favoriteTips.remove(tip.id)
            Snackbar.make(
                findViewById(android.R.id.content),
                getString(R.string.tips_removed_fav),
                Snackbar.LENGTH_SHORT
            ).show()
        } else {
            favoriteTips.add(tip.id)
            Snackbar.make(
                findViewById(android.R.id.content),
                getString(R.string.tips_added_fav),
                Snackbar.LENGTH_SHORT
            ).show()
        }
        saveFavorites()
        adapter.updateFavorites(favoriteTips)
    }

    private fun showTipDetail(tip: Tip) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_tip_detail, null)

        dialogView.findViewById<TextView>(R.id.textDetailIcon).text = tip.icon
        dialogView.findViewById<TextView>(R.id.textDetailTitle).text = tip.title
        dialogView.findViewById<TextView>(R.id.textDetailDescription).text = tip.description

        // Label category theo ngôn ngữ, dựa trên categoryId
        val categoryLabel = when (tip.categoryId) {
            "daily"    -> getString(R.string.cat_daily)
            "food"     -> getString(R.string.cat_food)
            "bills"    -> getString(R.string.cat_bills)
            "shopping" -> getString(R.string.cat_shopping)
            "savings"  -> getString(R.string.cat_savings)
            else       -> getString(R.string.cat_all)
        }
        dialogView.findViewById<TextView>(R.id.textDetailCategory).text = categoryLabel

        dialogView.findViewById<TextView>(R.id.textDetailBenefit).text = tip.benefit
        dialogView.findViewById<TextView>(R.id.textDetailHowTo).text = tip.howTo

        val isFav = favoriteTips.contains(tip.id)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton(getString(R.string.dialog_close), null)
            .setNeutralButton(
                if (isFav) getString(R.string.tips_unfavorite)
                else getString(R.string.tips_favorite)
            ) { _, _ -> toggleFavorite(tip) }
            .create()
            .show()
    }

    private fun showRandomTip() {
        if (allTips.isEmpty()) return
        showTipDetail(allTips.random())
    }

    private fun saveFavorites() {
        val prefs = getSharedPreferences("TipsPrefs", MODE_PRIVATE)
        prefs.edit().putStringSet("favorites", favoriteTips).apply()
    }

    private fun loadFavorites() {
        val prefs = getSharedPreferences("TipsPrefs", MODE_PRIVATE)
        favoriteTips = prefs.getStringSet("favorites", emptySet())?.toMutableSet() ?: mutableSetOf()
    }

    private fun setupBottomNavigation() {
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNavigation.selectedItemId = R.id.nav_tips
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_statistics -> {
                    requireLoginThen {
                        startActivity(Intent(this, StatisticActivity::class.java))
                        finish()
                    }
                    true
                }
                R.id.nav_tips -> true
                R.id.nav_account -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun requireLoginThen(action: () -> Unit) {
        val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
        if (auth.currentUser != null) {
            action()
        } else {
            Toast.makeText(this, getString(R.string.login_required_stats), Toast.LENGTH_SHORT).show()
        }
    }

    /** DỮ LIỆU tip – hiện vẫn hard-code tiếng Việt, bạn có thể tách ra string sau */
    private fun loadTipsData(): List<Tip> {
        val r = resources
        return listOf(
            // SAVINGS
            Tip(
                "tip_1", "💰",
                r.getString(R.string.tip1_title),
                r.getString(R.string.tip1_desc),
                categoryId = "savings",
                benefit = r.getString(R.string.tip1_benefit),
                howTo = r.getString(R.string.tip1_howto)
            ),
            Tip(
                "tip_2", "🎯",
                r.getString(R.string.tip2_title),
                r.getString(R.string.tip2_desc),
                categoryId = "savings",
                benefit = r.getString(R.string.tip2_benefit),
                howTo = r.getString(R.string.tip2_howto)
            ),
            // DAILY
            Tip(
                "tip_6", "☕",
                r.getString(R.string.tip6_title),
                r.getString(R.string.tip6_desc),
                categoryId = "daily",
                benefit = r.getString(R.string.tip6_benefit),
                howTo = r.getString(R.string.tip6_howto)
            ),
            // FOOD
            Tip(
                "tip_11", "🍜",
                r.getString(R.string.tip11_title),
                r.getString(R.string.tip11_desc),
                categoryId = "food",
                benefit = r.getString(R.string.tip11_benefit),
                howTo = r.getString(R.string.tip11_howto)
            ),
            // BILLS
            Tip(
                "tip_16", "🔌",
                r.getString(R.string.tip16_title),
                r.getString(R.string.tip16_desc),
                categoryId = "bills",
                benefit = r.getString(R.string.tip16_benefit),
                howTo = r.getString(R.string.tip16_howto)
            ),
            // SHOPPING
            Tip(
                "tip_21", "🛒",
                r.getString(R.string.tip21_title),
                r.getString(R.string.tip21_desc),
                categoryId = "shopping",
                benefit = r.getString(R.string.tip21_benefit),
                howTo = r.getString(R.string.tip21_howto)
            ),
        )
    }

}
data class Tip(
    val id: String,
    val icon: String,
    val title: String,
    val description: String,
    val categoryId: String,          // "daily" | "food" | "bills" | "shopping" | "savings" | ...
    val benefit: String = "",
    val howTo: String = ""
)
class TipsAdapter(
    private var tips: List<Tip>,
    private var favorites: Set<String>,
    private val onFavoriteClick: (Tip) -> Unit,
    private val onTipClick: (Tip) -> Unit
) : RecyclerView.Adapter<TipsAdapter.TipViewHolder>() {

    fun updateTips(newTips: List<Tip>) {
        tips = newTips
        notifyDataSetChanged()
    }

    fun updateFavorites(newFavorites: Set<String>) {
        favorites = newFavorites
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TipViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tip, parent, false)
        return TipViewHolder(view)
    }

    override fun onBindViewHolder(holder: TipViewHolder, position: Int) {
        holder.bind(tips[position], favorites.contains(tips[position].id))
    }

    override fun getItemCount() = tips.size

    inner class TipViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iconText: TextView = itemView.findViewById(R.id.textTipIcon)
        private val titleText: TextView = itemView.findViewById(R.id.textTipTitle)
        private val descriptionText: TextView = itemView.findViewById(R.id.textTipDescription)
        private val categoryChip: com.google.android.material.chip.Chip =
            itemView.findViewById(R.id.chipCategory)
        private val favoriteIcon: ImageView = itemView.findViewById(R.id.iconFavorite)
        private val cardView: MaterialCardView = itemView.findViewById(R.id.cardTip)

        fun bind(tip: Tip, isFavorite: Boolean) {
            val ctx = itemView.context

            iconText.text = tip.icon
            titleText.text = tip.title
            descriptionText.text = tip.description

            // Chip hiển thị label theo ngôn ngữ từ categoryId (dùng strings.xml)
            categoryChip.text = when (tip.categoryId) {
                "daily"    -> ctx.getString(R.string.cat_daily)
                "food"     -> ctx.getString(R.string.cat_food)
                "bills"    -> ctx.getString(R.string.cat_bills)
                "shopping" -> ctx.getString(R.string.cat_shopping)
                "savings"  -> ctx.getString(R.string.cat_savings)
                else       -> ctx.getString(R.string.cat_all)
            }

            favoriteIcon.setImageResource(
                if (isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline
            )

            favoriteIcon.setOnClickListener { onFavoriteClick(tip) }
            cardView.setOnClickListener { onTipClick(tip) }
        }
    }
}
