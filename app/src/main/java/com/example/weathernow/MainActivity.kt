package com.example.weathernow

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {

    private val apiKey = "95818f02e76daf538f076e780b8f3a20"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(WeatherApi::class.java)

        setContent {
            WeatherScreen(api, apiKey)
        }
    }
}

@Composable
fun WeatherScreen(api: WeatherApi, apiKey: String) {

    var city by remember { mutableStateOf("") }
    var temperature by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("") }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("Enter City") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (city.isNotEmpty()) {
                    (context as ComponentActivity).lifecycleScope.launch {
                        try {
                            val response = api.getWeather(city, apiKey)
                            temperature = "${response.main.temp} °C"
                            condition = response.weather[0].main
                        } catch (e: Exception) {
                            Toast.makeText(context, "City not found", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(context, "Enter city name", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            Text("Get Weather")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = temperature, fontSize = 28.sp)
        Text(text = condition, fontSize = 20.sp)
    }
}