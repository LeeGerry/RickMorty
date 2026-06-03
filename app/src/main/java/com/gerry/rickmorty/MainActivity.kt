package com.gerry.rickmorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gerry.rickmorty.features.detail.CharacterDetailScreen
import com.gerry.rickmorty.features.list.CharacterListScreen
import com.gerry.rickmorty.ui.theme.RickMortyTheme
import com.gerry.rickmorty.features.detail.CharacterDetailViewModel
import com.gerry.rickmorty.features.list.CharacterListViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RickMortyTheme {
                RickMortyApp()
            }
        }
    }
}

@Composable
fun RickMortyApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            val viewModel: CharacterListViewModel = viewModel()
            CharacterListScreen(
                viewModel = viewModel,
                onCharacterClick = { character ->
                    navController.navigate("detail/${character.id}")
                }
            )
        }
        composable(
            "detail/{characterId}",
            arguments = listOf(navArgument("characterId") { type = NavType.IntType })
        ) { backStackEntry ->
            //val characterId = backStackEntry.arguments?.getInt("characterId") ?: return@composable
            val viewModel: CharacterDetailViewModel = viewModel()
            CharacterDetailScreen(
                viewModel = viewModel,
                //characterId = characterId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
