package suai.lokteva.coffein

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity(), OnVisibilityChangeListener {
    private lateinit var bottomBar: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val host: NavHostFragment =
            supportFragmentManager
                .findFragmentById(R.id.navFragment) as NavHostFragment? ?: return
        val navController = host.navController
        bottomBar = findViewById(R.id.navigation)
        bottomBar.setupWithNavController(navController)
        val actionBar = supportActionBar
        if (actionBar != null) {
            NavigationUI.setupActionBarWithNavController(this, navController)
        }
        bottomBar.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.action_menu -> {
                    navController.navigate(R.id.menuFragment)
                    true
                }
                R.id.action_basket -> {
                    navController.navigate(R.id.carfFragment)
                    true
                }
                R.id.action_profile -> {
                    navController.navigate(R.id.personFragment)
                    true
                }
                R.id.action_main -> {
                    navController.navigate(R.id.mainFragment)
                    true
                }
                else -> false
            }
        }
    }

    override fun onToggleBottomBarVisibility(isVisible: Boolean) {
        bottomBar.visibility = if (isVisible) View.VISIBLE else View.GONE
    }
}
