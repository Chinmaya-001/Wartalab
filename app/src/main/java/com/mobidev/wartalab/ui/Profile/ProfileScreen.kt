package com.mobidev.wartalab.ui.Profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ExitToApp
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.mobidev.wartalab.data.viewModel.AuthViewModel
import com.mobidev.wartalab.manager.SessionManager
import com.mobidev.wartalab.ui.navigation.Routes
import com.mobidev.wartalab.ui.theme.urbanist

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    onLogoutClick: () -> Unit={
        authViewModel.logout()
        navController.navigate(Routes.login){
            popUpTo(0)
        }
    }

){
    val currentUserId = SessionManager.userId ?: 0L
    val user by authViewModel.searchedUsers.collectAsState()

    LaunchedEffect(Unit) {
        authViewModel.getUserById(currentUserId)
    }
    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.background(color = Color.Transparent),
                title = {
                    Text(
                        "Profile",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        fontFamily = urbanist,
                        textAlign = TextAlign.Center
                    )
                },
                navigationIcon = {
                    Icon(
                        Icons.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFF333333),
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(24.dp)
                            .clickable(
                                onClick = {
                                    navController.popBackStack()
                                }
                            ),

                    )
                },

            )
        }
    ) {innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(
                    color = Color(0xFFFAF8FF)
                )
        ) {
            Card(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)

            ){
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF315929)
                        ),
                        modifier = Modifier
                            .padding(12.dp)
                            .align(Alignment.CenterHorizontally),
                        elevation = CardDefaults.elevatedCardElevation(8.dp),
                        shape = CircleShape
                    ) {
                        Icon(
                            Icons.Outlined.Person,
                            contentDescription = "Profile",
                            tint = Color.White,
                            modifier = Modifier
                                .size(130.dp)
                                .padding(12.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            user?.name ?:"Name",
                            fontFamily = urbanist,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                        )
                        Spacer(modifier = Modifier.padding(8.dp))
                        Text(
                            "|",
                            fontFamily = urbanist,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Thin,
                            modifier = Modifier
                        )
                        Spacer(modifier = Modifier.padding(8.dp))
                        Text(
                            user?.email ?:"Email",
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1,
                            fontFamily = urbanist,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clip(
                        shape = RoundedCornerShape(16.dp)
                    )
                    .background(color = Color.White)

            ) {
                TabBar(
                    title = "Update Details",
                    icon = Icons.Default.Edit,
                    onClick = {
                        navController.navigate(Routes.editDetails)
                    }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                TabBar(
                    title = "Logout",
                    icon = Icons.Outlined.ExitToApp,
                    onClick = {
                        onLogoutClick()
                    }
                )
//                HorizontalDivider()
//                TabBar()
//                HorizontalDivider()
//                TabBar()
//                HorizontalDivider()

            }
        }
    }
}

@Composable
fun TabBar(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
){
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .clickable(
                onClick = {
                    onClick()
                }
            )
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {

                },
                modifier = Modifier
                    .padding(16.dp)
                    .size(32.dp)
                    .clip(shape = CircleShape)
                    .background(
                        Color(0xFF315929)
                    )
            ) {
                Icon(
                    icon,
                    contentDescription = "",
                    tint = Color.White
                )
            }
            Text(
                title,
                fontFamily = urbanist,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Icon(
            Icons.Outlined.KeyboardArrowRight,
            contentDescription = "",
        )
    }
}




