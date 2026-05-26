package com.lee.dnf

import android.os.Build
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lee.dnf.feature.auction.sold.AuctionSoldScreen
import com.lee.dnf.feature.character.avatar.CharacterAvatarScreen
import com.lee.dnf.feature.character.buff.CharacterBuffScreen
import com.lee.dnf.feature.character.creature.CharacterCreatureScreen
import com.lee.dnf.feature.character.detail.CharacterDetailScreen
import com.lee.dnf.feature.character.dundam.DundamScreen
import com.lee.dnf.feature.character.equip.CharacterEquipScreen
import com.lee.dnf.feature.character.mist.CharacterMistScreen
import com.lee.dnf.feature.character.oath.CharacterOathScreen
import com.lee.dnf.feature.character.search.CharacterSearchScreen
import com.lee.dnf.feature.character.skill.CharacterSkillScreen
import com.lee.dnf.feature.character.status.CharacterStatusScreen
import com.lee.dnf.feature.character.timeline.CharacterTimelineScreen
import com.lee.dnf.feature.item.detail.ItemDetailScreen
import com.lee.dnf.feature.item.search.ItemSearchScreen
import com.lee.dnf.feature.item.set_detail.SetItemDetailScreen
import com.lee.dnf.feature.item.set_search.SetItemSearchScreen
import com.lee.dnf.feature.job.list.JobScreen
import com.lee.dnf.feature.job.skill_detail.JobSkillDetailScreen
import com.lee.dnf.feature.job.skill_list.JobSkillScreen
import com.lee.dnf.feature.main.MainScreen
import com.lee.dnf.ui.theme.DnfTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            WebView.setWebContentsDebuggingEnabled(true)
        }

        setContent {
            DnfTheme {
                val navController = rememberNavController()
                
                NavHost(navController = navController, startDestination = "main") {
                    composable("main") {
                        MainScreen(onNavigate = { route ->
                            navController.navigate(route)
                        })
                    }
                    composable("character_search") {
                        CharacterSearchScreen(
                            onNavigateDetail = { serverId, characterId ->
                                navController.navigate("character_detail/$serverId/$characterId")
                            },
                            onNavigateDundam = { serverId, characterId ->
                                navController.navigate("dundam/$serverId/$characterId")
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "dundam/{serverId}/{characterId}",
                        arguments = listOf(
                            navArgument("serverId") { type = NavType.StringType },
                            navArgument("characterId") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val serverId = backStackEntry.arguments?.getString("serverId") ?: ""
                        val characterId = backStackEntry.arguments?.getString("characterId") ?: ""
                        DundamScreen(
                            serverId = serverId,
                            characterId = characterId,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "character_detail/{serverId}/{characterId}",
                        arguments = listOf(
                            navArgument("serverId") { type = NavType.StringType },
                            navArgument("characterId") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val serverId = backStackEntry.arguments?.getString("serverId") ?: ""
                        val characterId = backStackEntry.arguments?.getString("characterId") ?: ""
                        CharacterDetailScreen(
                            onBack = { navController.popBackStack() },
                            onMenuClick = { route ->
                                navController.navigate("$route/$serverId/$characterId")
                            }
                        )
                    }
                    
                    val detailArgs = listOf(
                        navArgument("serverId") { type = NavType.StringType },
                        navArgument("characterId") { type = NavType.StringType }
                    )

                    composable(route = "character_status/{serverId}/{characterId}", arguments = detailArgs) { CharacterStatusScreen(onBack = { navController.popBackStack() }) }
                    composable(route = "character_equip/{serverId}/{characterId}", arguments = detailArgs) { CharacterEquipScreen(onBack = { navController.popBackStack() }) }
                    composable(route = "character_avatar/{serverId}/{characterId}", arguments = detailArgs) { CharacterAvatarScreen(onBack = { navController.popBackStack() }) }
                    composable(route = "character_creature/{serverId}/{characterId}", arguments = detailArgs) { CharacterCreatureScreen(onBack = { navController.popBackStack() }) }
                    composable(route = "character_oath/{serverId}/{characterId}", arguments = detailArgs) { CharacterOathScreen(onBack = { navController.popBackStack() }) }
                    composable(route = "character_mist/{serverId}/{characterId}", arguments = detailArgs) { CharacterMistScreen(onBack = { navController.popBackStack() }) }
                    composable(route = "character_skill/{serverId}/{characterId}", arguments = detailArgs) { CharacterSkillScreen(onBack = { navController.popBackStack() }) }
                    composable(route = "buff_equip/{serverId}/{characterId}", arguments = detailArgs) { CharacterBuffScreen(onBack = { navController.popBackStack() }) }
                    composable(route = "buff_avatar/{serverId}/{characterId}", arguments = detailArgs) { CharacterBuffScreen(onBack = { navController.popBackStack() }) }
                    composable(route = "buff_creature/{serverId}/{characterId}", arguments = detailArgs) { CharacterBuffScreen(onBack = { navController.popBackStack() }) }
                    composable(route = "character_timeline/{serverId}/{characterId}", arguments = detailArgs) { CharacterTimelineScreen(onBack = { navController.popBackStack() }) }

                    // Auction
                    composable("auction_sold") {
                        AuctionSoldScreen(onBack = { navController.popBackStack() })
                    }

                    // Item
                    composable("item_search") {
                        ItemSearchScreen(
                            onNavigateDetail = { itemId ->
                                navController.navigate("item_detail/$itemId")
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "item_detail/{itemId}",
                        arguments = listOf(navArgument("itemId") { type = NavType.StringType })
                    ) {
                        ItemDetailScreen(onBack = { navController.popBackStack() })
                    }

                    composable("set_item_search") {
                        SetItemSearchScreen(
                            onNavigateDetail = { setItemId ->
                                navController.navigate("set_item_detail/$setItemId")
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "set_item_detail/{setItemId}",
                        arguments = listOf(navArgument("setItemId") { type = NavType.StringType })
                    ) {
                        SetItemDetailScreen(
                            onBack = { navController.popBackStack() },
                            onNavigateItemDetail = { itemId ->
                                navController.navigate("item_detail/$itemId")
                            }
                        )
                    }

                    // Job
                    composable("jobs") {
                        JobScreen(
                            onNavigateSkillList = { jobId, jobGrowId ->
                                val route = if (jobGrowId != null) {
                                    "job_skills/$jobId?jobGrowId=$jobGrowId"
                                } else {
                                    "job_skills/$jobId"
                                }
                                navController.navigate(route)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "job_skills/{jobId}?jobGrowId={jobGrowId}",
                        arguments = listOf(
                            navArgument("jobId") { type = NavType.StringType },
                            navArgument("jobGrowId") { 
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStackEntry ->
                        val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
                        JobSkillScreen(
                            onNavigateSkillDetail = { skillId ->
                                navController.navigate("job_skill_detail/$jobId/$skillId")
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "job_skill_detail/{jobId}/{skillId}",
                        arguments = listOf(
                            navArgument("jobId") { type = NavType.StringType },
                            navArgument("skillId") { type = NavType.StringType }
                        )
                    ) {
                        JobSkillDetailScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComingSoonScreen(title: String, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("준비 중") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Text("$title 기능은 준비 중입니다.")
        }
    }
}
