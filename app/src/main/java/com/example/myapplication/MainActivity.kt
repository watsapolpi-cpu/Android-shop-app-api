package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val cartViewModel: CartViewModel = viewModel()
                val orderHistoryViewModel: OrderHistoryViewModel = viewModel()

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val cartItems by cartViewModel.cartItems.observeAsState(emptyList())
                val cartItemCount = cartItems.sumOf { it.quantity }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color(0xFF5D4037),
                                titleContentColor = Color.White
                            ),
                            title = { Text("Shop App") },
                            actions = {
                                IconButton(onClick = {
                                    navController.navigate("cart")
                                }) {
                                    BadgedBox(
                                        badge = {
                                            if (cartItemCount > 0) {
                                                Badge { Text(cartItemCount.toString()) }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ShoppingCart,
                                            contentDescription = "Cart",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        )
                    },
                    bottomBar = {
                        NavigationBar(containerColor = Color(0xFF5D4037)) {
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                label = { Text("Shop", color = Color.White) },
                                selected = currentRoute == "all_products",
                                onClick = {
                                    if (currentRoute != "all_products") {
                                        navController.navigate("all_products") {
                                            popUpTo(navController.graph.startDestinationId)
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF5D4037),
                                    indicatorColor = Color(0xFFD7CCC8),
                                    unselectedIconColor = Color.White
                                )
                            )
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.History, contentDescription = "History") },
                                label = { Text("History", color = Color.White) },
                                selected = currentRoute == "history",
                                onClick = {
                                    navController.navigate("history") {
                                        launchSingleTop = true
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF5D4037),
                                    indicatorColor = Color(0xFFD7CCC8),
                                    unselectedIconColor = Color.White
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "all_products",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("all_products") {
                            AllProductsScreen(
                                onProductClick = { productId ->
                                    navController.navigate("product_detail/$productId")
                                }
                            )
                        }
                        composable(
                            route = "product_detail/{productId}",
                            arguments = listOf(navArgument("productId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
                            ProductDetailScreen(
                                productId = productId,
                                cartViewModel = cartViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("cart") {
                            CartScreen(
                                cartViewModel = cartViewModel,
                                orderHistoryViewModel = orderHistoryViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("history") {
                            OrderHistoryScreen(orderHistoryViewModel = orderHistoryViewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItem(product: Products, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AsyncImage(
                model = product.image,
                contentDescription = product.title,
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(product.title, fontWeight = FontWeight.Bold)
            Text("Price: $${product.price}", fontSize = 18.sp, color = Color(0xFF5D4037))
            Text("Category: ${product.category}")
            Text("Rating: ${product.rating.rate} (${product.rating.count})")
        }
    }
}

@Composable
fun AllProductsScreen(
    onProductClick: (Int) -> Unit,
    viewModel: ProductViewModel = viewModel(factory = ProductViewModelFactory(ProductRepository()))
) {
    val state = viewModel.allProduct.observeAsState()
    LaunchedEffect(Unit) { viewModel.loadAllProducts() }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        when (val result = state.value) {
            is Resource.Loading -> CircularProgressIndicator()
            is Resource.Success -> {
                LazyColumn {
                    items(result.data ?: emptyList()) { product ->
                        ProductItem(product = product, onClick = { onProductClick(product.id) })
                    }
                }
            }
            is Resource.Error -> Text(text = result.message ?: "Error")
            null -> Unit
        }
    }
}

@Composable
fun ProductDetailScreen(
    productId: Int,
    cartViewModel: CartViewModel,
    onNavigateBack: () -> Unit,
    viewModel: ProductViewModel = viewModel(factory = ProductViewModelFactory(ProductRepository()))
) {
    val state = viewModel.product.observeAsState()
    var quantity by remember { mutableIntStateOf(1) }

    LaunchedEffect(productId) { viewModel.loadProduct(productId) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        when (val result = state.value) {
            is Resource.Loading -> CircularProgressIndicator()
            is Resource.Success -> {
                val product = result.data
                if (product != null) {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        item {
                            AsyncImage(
                                model = product.image,
                                contentDescription = product.title,
                                modifier = Modifier.fillMaxWidth().height(300.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(product.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("$${product.price}", fontSize = 28.sp, color = Color(0xFF5D4037), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Category: ${product.category}", fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Rating: ${product.rating.rate} ⭐ (${product.rating.count} reviews)", fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Description", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(product.description, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Select Quantity", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { if (quantity > 1) quantity-- }, enabled = quantity > 1) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                                    }
                                    Text(quantity.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
                                    IconButton(onClick = { quantity++ }) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase")
                                    }
                                }
                                Text(
                                    "Total: $${String.format(Locale.getDefault(), "%.2f", product.price * quantity)}",
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5D4037)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { cartViewModel.addToCart(product, quantity); onNavigateBack() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Add to Cart", fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
            is Resource.Error -> Text(text = result.message ?: "Error")
            null -> Unit
        }
    }
}

@Composable
fun CartScreen(
    cartViewModel: CartViewModel,
    orderHistoryViewModel: OrderHistoryViewModel,
    onNavigateBack: () -> Unit
) {
    val cartItems by cartViewModel.cartItems.observeAsState(emptyList())
    val totalPrice = cartItems.sumOf { it.product.price * it.quantity }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (cartItems.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("Your cart is empty", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onNavigateBack) { Text("Continue Shopping") }
            }
        } else {
            Text("Shopping Cart", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(cartItems) { cartItem ->
                    CartItemCard(
                        cartItem = cartItem,
                        onQuantityChange = { cartViewModel.updateQuantity(cartItem.product.id, it) },
                        onRemove = { cartViewModel.removeFromCart(cartItem.product.id) }
                    )
                }
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total:", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("$${String.format(Locale.getDefault(), "%.2f", totalPrice)}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5D4037))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            orderHistoryViewModel.addOrder(cartItems, totalPrice)
                            cartViewModel.clearCart()
                            onNavigateBack()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Checkout", fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemCard(cartItem: CartItem, onQuantityChange: (Int) -> Unit, onRemove: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(modifier = Modifier.padding(16.dp)) {
            AsyncImage(
                model = cartItem.product.image,
                contentDescription = cartItem.product.title,
                modifier = Modifier.width(80.dp).height(80.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(cartItem.product.title, fontWeight = FontWeight.Bold, maxLines = 2)
                Spacer(modifier = Modifier.height(4.dp))
                Text("$${cartItem.product.price}", color = Color(0xFF5D4037), fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (cartItem.quantity > 1) onQuantityChange(cartItem.quantity - 1) else onRemove() }) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }
                    Text(cartItem.quantity.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                    IconButton(onClick = { onQuantityChange(cartItem.quantity + 1) }) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("$${String.format(Locale.getDefault(), "%.2f", cartItem.product.price * cartItem.quantity)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5D4037))
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onRemove, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("Remove")
                }
            }
        }
    }
}

@Composable
fun OrderHistoryScreen(orderHistoryViewModel: OrderHistoryViewModel) {
    val orders by orderHistoryViewModel.orders.observeAsState(emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (orders.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(imageVector = Icons.Default.History, contentDescription = "No History", modifier = Modifier.width(120.dp).height(120.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                Text("No order history", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Your completed orders will appear here", fontSize = 14.sp, color = Color.Gray)
            }
        } else {
            Text("Order History", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
            LazyColumn {
                items(orders) { order ->
                    OrderCard(order = order)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun OrderCard(order: Order) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Order #${order.orderId}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(order.date, fontSize = 12.sp, color = Color.Gray)
                }
                Text("$${String.format(Locale.getDefault(), "%.2f", order.totalPrice)}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5D4037))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("${order.items.size} item(s) • ${order.items.sumOf { it.quantity }} piece(s)", fontSize = 14.sp, color = Color.Gray)

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(12.dp))
                order.items.forEach { item ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        AsyncImage(
                            model = item.product.image,
                            contentDescription = item.product.title,
                            modifier = Modifier.width(60.dp).height(60.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.product.title, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 2)
                            Text("Qty: ${item.quantity}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Text("$${String.format(Locale.getDefault(), "%.2f", item.product.price * item.quantity)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5D4037))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            } else {
                Text("Tap to view details", fontSize = 12.sp, color = Color(0xFF5D4037), modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}