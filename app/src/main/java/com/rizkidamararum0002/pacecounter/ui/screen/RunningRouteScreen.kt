package com.rizkidamararum0002.pacecounter.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.SubcomposeAsyncImage
import com.rizkidamararum0002.pacecounter.R
import com.rizkidamararum0002.pacecounter.database.PaceDb
import com.rizkidamararum0002.pacecounter.model.RoutePost
import com.rizkidamararum0002.pacecounter.model.RunningRoute
import com.rizkidamararum0002.pacecounter.util.AuthSession
import com.rizkidamararum0002.pacecounter.util.SettingsPreferences
import com.rizkidamararum0002.pacecounter.util.ViewModelFactory
import com.rizkidamararum0002.pacecounter.viewmodel.MainViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunningRouteScreen(
    navController: NavHostController,
    authSession: AuthSession,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val database = PaceDb.getInstance(context)
    val preferences = SettingsPreferences(context)
    val factory = ViewModelFactory(database.dao, preferences)
    val viewModel: MainViewModel = viewModel(factory = factory)
    val routeState by viewModel.runningRoutes.collectAsState()
    val requestState by viewModel.routePostRequestState.collectAsState()
    val routePosts by viewModel.getRoutePosts(authSession.email).collectAsState(initial = emptyList())
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var note by rememberSaveable { mutableStateOf("") }
    var distanceInput by rememberSaveable { mutableStateOf("") }
    var startPointInput by rememberSaveable { mutableStateOf("") }
    var cityInput by rememberSaveable { mutableStateOf("") }
    val deleteTarget = remember { mutableStateOf<RoutePost?>(null) }
    var editingPost by remember { mutableStateOf<RoutePost?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedImageUri = uri
    }

    LaunchedEffect(Unit) {
        viewModel.loadBandungRunningRoutes(context)
    }

    LaunchedEffect(requestState.isSuccess) {
        if (requestState.isSuccess) {
            selectedImageUri = null
            note = ""
            distanceInput = ""
            startPointInput = ""
            cityInput = ""
            editingPost = null
        }
    }

    if (deleteTarget.value != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget.value = null },
            title = { Text(stringResource(R.string.route_post_delete_title)) },
            text = { Text(stringResource(R.string.route_post_delete_message)) },
            confirmButton = {
                Button(
                    enabled = !requestState.isLoading,
                    onClick = {
                        deleteTarget.value?.let { viewModel.deleteRoutePost(context, it) }
                        deleteTarget.value = null
                    }
                ) {
                    Text(stringResource(R.string.btn_confirm_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget.value = null }) {
                    Text(stringResource(R.string.btn_cancel_delete))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = { Text(stringResource(R.string.running_route_title)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadBandungRunningRoutes(context) }) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = stringResource(R.string.running_route_refresh)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                when {
                    routeState.isLoading -> LoadingCard()
                    routeState.hasError -> MessageCard(text = stringResource(R.string.running_route_error))
                    else -> RouteSection(
                        items = routeState.items,
                        isOffline = routeState.isOffline
                    )
                }
            }

            if (requestState.isNoInternet) {
                item { MessageCard(text = stringResource(R.string.no_internet_message)) }
            }

            if (requestState.hasError) {
                item { MessageCard(text = stringResource(R.string.route_post_error)) }
            }

            item {
                Text(
                    text = stringResource(R.string.route_post_list_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (routePosts.isEmpty()) {
                item { MessageCard(text = stringResource(R.string.route_post_empty)) }
            } else {
                items(routePosts, key = { post -> post.id }) { post ->
                    RoutePostCard(
                        post = post,
                        onEdit = {
                            viewModel.clearRoutePostRequestState()
                            editingPost = post
                            selectedImageUri = null
                            note = post.note
                            distanceInput = String.format(Locale.US, "%.1f", post.distanceKm)
                            startPointInput = post.startPoint
                            cityInput = post.city
                        },
                        onDelete = {
                            viewModel.clearRoutePostRequestState()
                            deleteTarget.value = post
                        }
                    )
                }
            }

            item {
                RoutePostForm(
                    note = note,
                    distanceInput = distanceInput,
                    startPoint = startPointInput,
                    city = cityInput,
                    isEditMode = editingPost != null,
                    selectedImageUri = selectedImageUri,
                    isLoading = requestState.isLoading,
                    onNoteChange = {
                        note = it
                        viewModel.clearRoutePostRequestState()
                    },
                    onDistanceChange = {
                        if (it.matches(Regex("^[0-9.,]*$"))) {
                            distanceInput = it
                        }
                        viewModel.clearRoutePostRequestState()
                    },
                    onStartPointChange = {
                        startPointInput = it
                        viewModel.clearRoutePostRequestState()
                    },
                    onCityChange = {
                        cityInput = it
                        viewModel.clearRoutePostRequestState()
                    },
                    onCancelEdit = {
                        editingPost = null
                        selectedImageUri = null
                        note = ""
                        distanceInput = ""
                        startPointInput = ""
                        cityInput = ""
                        viewModel.clearRoutePostRequestState()
                    },
                    onPickImage = {
                        viewModel.clearRoutePostRequestState()
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onSubmit = {
                        val distanceKm = distanceInput.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val post = editingPost

                        if (post == null) {
                            selectedImageUri?.let { imageUri ->
                                viewModel.submitRoutePost(
                                    context = context,
                                    ownerEmail = authSession.email,
                                    note = note,
                                    distanceKm = distanceKm,
                                    startPoint = startPointInput,
                                    city = cityInput,
                                    imageUri = imageUri
                                )
                            }
                        } else {
                            viewModel.updateRoutePost(
                                context = context,
                                post = post,
                                note = note,
                                distanceKm = distanceKm,
                                startPoint = startPointInput,
                                city = cityInput,
                                imageUri = selectedImageUri
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun RouteSection(
    items: List<RunningRoute>,
    isOffline: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isOffline) {
            MessageCard(text = stringResource(R.string.running_route_offline))
        }
        items.forEach { item ->
            RunningRouteCard(item = item)
        }
    }
}

@Composable
private fun LoadingCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun MessageCard(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun RunningRouteCard(item: RunningRoute) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            RouteNetworkImage(
                model = item.imageUrl,
                contentDescription = stringResource(R.string.running_route_image),
                loadingText = stringResource(R.string.running_route_image_loading),
                errorText = stringResource(R.string.running_route_image_error)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.routeName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            RouteInfoRow(
                icon = Icons.Default.Route,
                text = stringResource(
                    R.string.running_route_distance,
                    String.format(Locale.US, "%.1f", item.distanceKm)
                )
            )
            RouteInfoRow(
                icon = Icons.Default.LocationOn,
                text = stringResource(R.string.running_route_start_point, item.startPoint)
            )
            RouteInfoRow(
                icon = Icons.Default.LocationOn,
                text = stringResource(R.string.running_route_city, item.city)
            )
        }
    }
}

@Composable
private fun RoutePostForm(
    note: String,
    distanceInput: String,
    startPoint: String,
    city: String,
    isEditMode: Boolean,
    selectedImageUri: Uri?,
    isLoading: Boolean,
    onNoteChange: (String) -> Unit,
    onDistanceChange: (String) -> Unit,
    onStartPointChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onCancelEdit: () -> Unit,
    onPickImage: () -> Unit,
    onSubmit: () -> Unit
) {
    val distanceValue = distanceInput.replace(",", ".").toDoubleOrNull()
    val canSubmit = note.isNotBlank() &&
        distanceValue != null &&
        distanceValue > 0 &&
        startPoint.isNotBlank() &&
        city.isNotBlank() &&
        (selectedImageUri != null || isEditMode) &&
        !isLoading

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(
                    if (isEditMode) R.string.route_post_edit_title else R.string.route_post_form_title
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                label = { Text(stringResource(R.string.route_post_note_label)) },
                placeholder = { Text(stringResource(R.string.route_post_note_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            OutlinedTextField(
                value = distanceInput,
                onValueChange = onDistanceChange,
                label = { Text(stringResource(R.string.route_post_distance_label)) },
                placeholder = { Text(stringResource(R.string.route_post_distance_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            OutlinedTextField(
                value = startPoint,
                onValueChange = onStartPointChange,
                label = { Text(stringResource(R.string.route_post_start_point_label)) },
                placeholder = { Text(stringResource(R.string.route_post_start_point_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = city,
                onValueChange = onCityChange,
                label = { Text(stringResource(R.string.route_post_city_label)) },
                placeholder = { Text(stringResource(R.string.route_post_city_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            selectedImageUri?.let { uri ->
                RouteNetworkImage(
                    model = uri,
                    contentDescription = stringResource(R.string.route_post_selected_image),
                    loadingText = stringResource(R.string.route_post_image_loading),
                    errorText = stringResource(R.string.route_post_image_error)
                )
            }

            OutlinedButton(
                onClick = onPickImage,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Image, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(stringResource(R.string.route_post_choose_image))
            }

            Button(
                onClick = onSubmit,
                enabled = canSubmit,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(end = 8.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Upload, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                }
                Text(
                    stringResource(
                        if (isEditMode) R.string.route_post_update else R.string.route_post_submit
                    )
                )
            }

            if (isEditMode) {
                TextButton(
                    onClick = onCancelEdit,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.route_post_cancel_edit))
                }
            }
        }
    }
}

@Composable
private fun RoutePostCard(
    post: RoutePost,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            RouteNetworkImage(
                model = post.imageUri,
                contentDescription = stringResource(R.string.route_post_image),
                loadingText = stringResource(R.string.route_post_image_loading),
                errorText = stringResource(R.string.route_post_image_error)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = post.note,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            RouteInfoRow(
                icon = Icons.Default.Route,
                text = stringResource(
                    R.string.running_route_distance,
                    String.format(Locale.US, "%.1f", post.distanceKm)
                )
            )
            RouteInfoRow(
                icon = Icons.Default.LocationOn,
                text = stringResource(R.string.running_route_start_point, post.startPoint)
            )
            RouteInfoRow(
                icon = Icons.Default.LocationOn,
                text = stringResource(R.string.running_route_city, post.city)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(stringResource(R.string.route_post_edit))
                }
                TextButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(stringResource(R.string.btn_confirm_delete))
                }
            }
        }
    }
}

@Composable
private fun RouteNetworkImage(
    model: Any?,
    contentDescription: String,
    loadingText: String,
    errorText: String,
    modifier: Modifier = Modifier
) {
    SubcomposeAsyncImage(
        model = model,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(12.dp)),
        loading = {
            ImageStateBox {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
                Text(
                    text = loadingText,
                    modifier = Modifier.alpha(0.75f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        error = {
            ImageStateBox {
                Icon(
                    imageVector = Icons.Default.ImageNotSupported,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}

@Composable
private fun ImageStateBox(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = content
        )
    }
}

@Composable
private fun RouteInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
