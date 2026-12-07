package com.example.pawpal

import com.example.pawpal.domain.model.CareTask

import com.example.pawpal.domain.model.Pet

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pawpal.presentation.screen.AddPetScreen
import com.example.pawpal.presentation.screen.LoginScreen
import com.example.pawpal.presentation.screen.CareTaskScreen
import com.example.pawpal.presentation.screen.DetailScreen
import com.example.pawpal.presentation.screen.CompletedTasksScreen
import com.example.pawpal.presentation.screen.NearMeScreen
import com.example.pawpal.presentation.screen.TipsScreen
import com.example.pawpal.presentation.navigation.HomeRoute
import com.example.pawpal.presentation.viewmodel.HomeViewModel
import com.example.pawpal.presentation.viewmodel.LoginViewModel
import com.example.pawpal.presentation.viewmodel.TasksViewModel
import com.example.pawpal.presentation.theme.PawPalTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("PawPalLifecycle", "Activity onCreate")

        setContent {
            PawPalTheme {
                PawPalApp()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("PawPalLifecycle", "Activity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("PawPalLifecycle", "Activity onResume")
    }

    override fun onPause() {
        Log.d("PawPalLifecycle", "Activity onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d("PawPalLifecycle", "Activity onStop")
        super.onStop()
    }

    override fun onDestroy() {
        Log.d("PawPalLifecycle", "Activity onDestroy")
        super.onDestroy()
    }
}

@Composable
fun PawPalApp() {

    val loginViewModel: LoginViewModel = koinViewModel()

    val state by loginViewModel.uiState
        .collectAsStateWithLifecycle()

    if (state.isLoggedIn) {

        PawPalMainContent(
            onSignOut = {
                loginViewModel.signOut()
            }
        )

    } else {

        PawPalRegistrationScreen(
            loginViewModel = loginViewModel
        )
    }
}

@Composable
fun PawPalMainContent(
    onSignOut: () -> Unit
) {

    val context = LocalContext.current
    val navController = rememberNavController()

    // Separate ViewModels for each authenticated session

    val sessionOwner = remember {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }

    DisposableEffect(sessionOwner) {
        onDispose {
            sessionOwner.viewModelStore.clear()
        }
    }

    // Notification permission

    var notificationPermissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT <
                    Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            notificationPermissionGranted = isGranted

            if (isGranted) {
                Log.d(
                    "PawPalNotifications",
                    "Permission granted"
                )
            } else {
                Log.w(
                    "PawPalNotifications",
                    "Permission denied"
                )
            }
        }

    LaunchedEffect(Unit) {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU &&
            !notificationPermissionGranted
        ) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }

    // Koin Dependency Injection

    val homeViewModel: HomeViewModel = koinViewModel(
        viewModelStoreOwner = sessionOwner
    )

    val tasksViewModel: TasksViewModel = koinViewModel(
        viewModelStoreOwner = sessionOwner
    )

    // Firestore reactive data

    val petList by homeViewModel.allPets
        .collectAsStateWithLifecycle()

    val homeState by homeViewModel.uiState
        .collectAsStateWithLifecycle()

    val tasksState by tasksViewModel.uiState
        .collectAsStateWithLifecycle()

    val taskList = tasksState.tasks

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        // HOME SCREEN

        composable("home") {

            Column(
                modifier = Modifier.fillMaxSize()
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 4.dp
                        ),
                    horizontalArrangement = Arrangement.End
                ) {

                    SignOutButton(
                        onSignOut = {

                            taskList.forEach { task ->

                                ReminderScheduler.cancelReminder(
                                    context,
                                    task.id
                                )
                            }

                            sessionOwner.viewModelStore.clear()

                            onSignOut()
                        }
                    )
                }

                Box(
                    modifier = Modifier.weight(1f)
                ) {

                    HomeRoute(
                        homeViewModel = homeViewModel,

                        onPetClick = { petId ->

                            navController.navigate(
                                "detail/$petId"
                            )
                        },

                        onAddPetClick = {
                            navController.navigate("addPet")
                        },

                        onTipsClick = {
                            navController.navigate("tips")
                        },

                        onNearMeClick = {
                            navController.navigate("nearMe")
                        }
                    )
                }
            }
        }

        // NEAR ME SCREEN

        composable("nearMe") {

            NearMeScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // ADD PET SCREEN

        composable("addPet") {

            AddPetScreen(

                onBackClick = {
                    navController.popBackStack()
                },

                onSavePet = { name, type, breed, age ->

                    val newPet = Pet(
                        name = name,
                        type = type,
                        breed = breed,
                        age = age
                    )

                    // Firestore generates the document ID

                    homeViewModel.addPet(newPet)

                    navController.popBackStack()
                }
            )
        }

        // EDIT PET SCREEN

        composable(
            route = "editPet/{petId}",
            arguments = listOf(
                navArgument("petId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val petId =
                backStackEntry.arguments?.getString("petId")

            val pet = petList.find { it.id == petId }

            if (pet != null) {

                var isSaving by remember {
                    mutableStateOf(false)
                }

                var editError by remember {
                    mutableStateOf<String?>(null)
                }

                AddPetScreen(
                    existingPet = pet,
                    isSaving = isSaving,
                    errorMessage = editError,

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onSavePet = { name, type, breed, age ->

                        isSaving = true
                        editError = null

                        val updatedPet = pet.copy(
                            name = name.trim(),
                            type = type.trim(),
                            breed = breed.trim(),
                            age = age.trim()
                        )

                        homeViewModel.updatePet(
                            pet = updatedPet,
                            onSuccess = {
                                isSaving = false
                                if (navController.currentBackStackEntry ==
                                    backStackEntry
                                ) {
                                    navController.popBackStack()
                                }
                            },
                            onError = { message ->
                                isSaving = false
                                editError = message
                            }
                        )
                    }
                )

            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (homeState.isLoading) {
                        CircularProgressIndicator()
                    } else {
                        Text(homeState.error ?: "Pet unavailable")

                        TextButton(onClick = homeViewModel::onRetry) {
                            Text("Retry")
                        }

                        TextButton(onClick = {
                            navController.popBackStack()
                        }) {
                            Text("Go back")
                        }
                    }
                }
            }
        }

        // PET DETAILS SCREEN

        composable(
            route = "detail/{petId}",

            arguments = listOf(
                navArgument("petId") {
                    type = NavType.StringType
                }
            )

        ) { backStackEntry ->

            val petId =
                backStackEntry.arguments?.getString("petId")

            val pet = petList.find {
                it.id == petId
            }

            if (pet != null) {

                Column(
                    modifier = Modifier.fillMaxSize()
                ) {

                    if (tasksState.isLoading) {

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    tasksState.error?.let { error ->

                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp)
                        )

                        TextButton(
                            onClick = tasksViewModel::onRetry
                        ) {
                            Text("Retry")
                        }
                    }

                    Box(
                        modifier = Modifier.weight(1f)
                    ) {

                        DetailScreen(

                            pet = pet,

                            tasks = taskList,

                            onBackClick = {
                                navController.popBackStack()
                            },

                            onAddTaskClick = {

                                navController.navigate(
                                    "addTask/${pet.id}"
                                )
                            },

                            onTaskClick = { taskId ->

                                navController.navigate(
                                    "editTask/${pet.id}/$taskId"
                                )
                            },

                            onTaskCompletedChange = { taskId, completed ->

                                val task = taskList.find {

                                    it.id == taskId &&
                                            it.petId == pet.id
                                }

                                if (task != null) {

                                    tasksViewModel.completeTask(
                                        taskId = taskId,
                                        completed = completed
                                    ) {

                                        if (completed) {

                                            ReminderScheduler.cancelReminder(
                                                context,
                                                taskId
                                            )

                                        } else {

                                            ReminderScheduler.scheduleReminder(
                                                context,
                                                task.copy(
                                                    isCompleted = false
                                                ),
                                                pet.name
                                            )
                                        }
                                    }
                                }
                            },

                            onEditPet = {
                                navController.navigate(
                                    "editPet/${pet.id}"
                                )
                            },

                            onCompletedTasksClick = {
                                navController.navigate(
                                    "completedTasks/${pet.id}"
                                )
                            },

                            onDeletePet = {

                                taskList
                                    .filter {
                                        it.petId == pet.id
                                    }
                                    .forEach { task ->

                                        ReminderScheduler.cancelReminder(
                                            context,
                                            task.id
                                        )
                                    }

                                homeViewModel.deletePet(pet.id)

                                navController.popBackStack()
                            }
                        )
                    }
                }

            } else {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    if (homeState.isLoading) {

                        CircularProgressIndicator()

                    } else {

                        Text(
                            text = homeState.error
                                ?: "Pet unavailable"
                        )

                        TextButton(
                            onClick = {
                                navController.popBackStack()
                            }
                        ) {
                            Text("Go back")
                        }
                    }
                }
            }
        }

        // COMPLETED TASKS SCREEN

        composable(
            route = "completedTasks/{petId}",
            arguments = listOf(
                navArgument("petId") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val petId = entry.arguments?.getString("petId")
            val pet = petList.find { it.id == petId }

            if (pet != null) {

                CompletedTasksScreen(
                    petName = pet.name,
                    tasks = taskList.filter {
                        it.petId == pet.id
                    },
                    isLoading = tasksState.isLoading,
                    error = tasksState.error,

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onRetry = tasksViewModel::onRetry,

                    onRestore = { taskId ->

                        val task = taskList.find {
                            it.id == taskId &&
                                it.petId == pet.id
                        }

                        if (task != null) {

                            tasksViewModel.completeTask(
                                taskId = taskId,
                                completed = false
                            ) {
                                ReminderScheduler.scheduleReminder(
                                    context,
                                    task.copy(isCompleted = false),
                                    pet.name
                                )
                            }
                        }
                    }
                )

            } else {

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (homeState.isLoading) {
                        CircularProgressIndicator()
                    } else {
                        Text(homeState.error ?: "Pet unavailable")
                        TextButton(onClick = {
                            navController.popBackStack()
                        }) {
                            Text("Go back")
                        }
                    }
                }
            }
        }

        // ADD CARE TASK SCREEN

        composable(
            route = "addTask/{petId}",

            arguments = listOf(
                navArgument("petId") {
                    type = NavType.StringType
                }
            )

        ) { backStackEntry ->

            val petId =
                backStackEntry.arguments?.getString("petId")

            val pet = petList.find {
                it.id == petId
            }

            if (pet != null) {

                Column(
                    modifier = Modifier.fillMaxSize()
                ) {

                    tasksState.error?.let { error ->

                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    Box(
                        modifier = Modifier.weight(1f)
                    ) {

                        CareTaskScreen(

                            pet = pet,

                            existingTask = null,

                            onBackClick = {
                                navController.popBackStack()
                            },

                            onSaveTask = { title, time, notes ->

                                val newTask = CareTask(
                                    petId = pet.id,
                                    title = title,
                                    time = time,
                                    notes = notes,
                                    isCompleted = false
                                )

                                tasksViewModel.addTask(newTask) { savedTask ->

                                    ReminderScheduler.scheduleReminder(
                                        context,
                                        savedTask,
                                        pet.name
                                    )

                                    navController.popBackStack()
                                }
                            }
                        )
                    }
                }

            } else {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    if (homeState.isLoading) {

                        CircularProgressIndicator()

                    } else {

                        Text("Pet unavailable")

                        TextButton(
                            onClick = {
                                navController.popBackStack()
                            }
                        ) {
                            Text("Go back")
                        }
                    }
                }
            }
        }

        // EDIT CARE TASK SCREEN

        composable(
            route = "editTask/{petId}/{taskId}",

            arguments = listOf(

                navArgument("petId") {
                    type = NavType.StringType
                },

                navArgument("taskId") {
                    type = NavType.StringType
                }
            )

        ) { backStackEntry ->

            val petId =
                backStackEntry.arguments?.getString("petId")

            val taskId =
                backStackEntry.arguments?.getString("taskId")

            val pet = petList.find {
                it.id == petId
            }

            val task = taskList.find {
                it.id == taskId &&
                        it.petId == petId
            }

            if (pet != null && task != null) {

                Column(
                    modifier = Modifier.fillMaxSize()
                ) {

                    tasksState.error?.let { error ->

                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    Box(
                        modifier = Modifier.weight(1f)
                    ) {

                        CareTaskScreen(

                            pet = pet,

                            existingTask = task,

                            onBackClick = {
                                navController.popBackStack()
                            },

                            onSaveTask = { title, time, notes ->

                                val updatedTask = task.copy(
                                    title = title,
                                    time = time,
                                    notes = notes
                                )

                                tasksViewModel.updateTask(
                                    updatedTask
                                ) {

                                    if (!updatedTask.isCompleted) {

                                        ReminderScheduler.scheduleReminder(
                                            context,
                                            updatedTask,
                                            pet.name
                                        )

                                    } else {

                                        ReminderScheduler.cancelReminder(
                                            context,
                                            task.id
                                        )
                                    }

                                    navController.popBackStack()
                                }
                            },

                            onDeleteTask = {

                                tasksViewModel.deleteTask(task.id) {

                                    ReminderScheduler.cancelReminder(
                                        context,
                                        task.id
                                    )

                                    navController.popBackStack()
                                }
                            }
                        )
                    }
                }

            } else {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    if (
                        homeState.isLoading ||
                        tasksState.isLoading
                    ) {

                        CircularProgressIndicator()

                    } else {

                        Text(
                            text = tasksState.error
                                ?: "Task unavailable"
                        )

                        TextButton(
                            onClick = {
                                navController.popBackStack()
                            }
                        ) {
                            Text("Go back")
                        }
                    }
                }
            }
        }

        // ONLINE TIPS SCREEN

        composable("tips") {
            TipsScreen(onBackClick = { navController.popBackStack() })
        }
    }
}

// LOGIN AND REGISTRATION SCREEN

@Composable
private fun PawPalRegistrationScreen(
    loginViewModel: LoginViewModel
) {
    val state by loginViewModel.uiState
        .collectAsStateWithLifecycle()

    LoginScreen(
        isLoading = state.isLoading,
        errorMessage = state.error,
        onSignIn = { email, password ->
            loginViewModel.signIn(email, password)
        },
        onSignUp = { email, password ->
            loginViewModel.signUp(email, password)
        }
    )
}

// SIGN OUT BUTTON WITH CONFIRMATION DIALOG

@Composable
fun SignOutButton(
    onSignOut: () -> Unit
) {

    var showDialog by remember {
        mutableStateOf(false)
    }

    FilledTonalButton(

        onClick = {
            showDialog = true
        },

        modifier = Modifier.heightIn(min = 48.dp),

        shape = RoundedCornerShape(24.dp),

        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),

        contentPadding = PaddingValues(
            horizontal = 16.dp,
            vertical = 8.dp
        )

    ) {

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )

        Spacer(
            modifier = Modifier.width(8.dp)
        )

        Text(
            text = "Sign out",
            style = MaterialTheme.typography.labelLarge
        )
    }

    if (showDialog) {

        AlertDialog(

            onDismissRequest = {
                showDialog = false
            },

            shape = RoundedCornerShape(28.dp),

            icon = {

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            },

            title = {
                Text("Sign out?")
            },

            text = {
                Text(
                    "Are you sure you want to sign out of your PawPal account?"
                )
            },

            confirmButton = {

                Button(

                    onClick = {
                        showDialog = false
                        onSignOut()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),

                    shape = RoundedCornerShape(20.dp)

                ) {
                    Text("Sign out")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
