package examm.example.weatherapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import examm.example.weatherapp.databinding.ActivityMainBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ✅ OpenWeatherMap API Key
// Example: 58ed5560bc5dab56e0f84582aabfed04

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // ✅ Proper view binding initialization
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Initial weather data fetch
        fetchWeatherData("London")

        // ✅ Setup search bar listener
        setupSearchCity()
    }

    // ------------------ 1. Search Function ------------------
    private fun setupSearchCity() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrBlank()) {
                    fetchWeatherData(query.trim())
                } else {
                    Toast.makeText(this@MainActivity, "Please enter a city name", Toast.LENGTH_SHORT).show()
                }
                binding.searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return false
            }
        })
    }


    // ------------------ 2. Weather Data Fetching Function ------------------
    private fun fetchWeatherData(cityName: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(APIinterface::class.java)

        val call = retrofit.getWeather(
            cityName,
            "58ed5560bc5dab56e0f84582aabfed04",
            "metric"
        )

        call.enqueue(object : Callback<WeatherApp> {
            override fun onResponse(call: Call<WeatherApp>, response: Response<WeatherApp>) {
                val responseBody = response.body()

                if (response.isSuccessful && responseBody != null) {
                    val main = responseBody.main
                    val wind = responseBody.wind
                    val sys = responseBody.sys
                    val weatherCondition = responseBody.weather.firstOrNull()?.main ?: "Unknown"

                    // ✅ Update UI safely
                    binding.apply {
                        tempreture.text = "${main.temp.toInt()}°C"
                        weather.text = weatherCondition
                        maxtemp.text = "Max Temp: ${main.temp_max.toInt()}°C"
                        mintemp.text = "Min Temp: ${main.temp_min.toInt()}°C"
                        humidity.text = "${main.humidity}%"
                        windspeed.text = "${wind.speed} m/s"
                        sunrise.text = formatTime(sys.sunrise.toLong())
                        sunset.text = formatTime(sys.sunset.toLong())
                        sea.text = "${main.pressure} hPa"
                        condition.text = weatherCondition
                        day.text = getDayName(System.currentTimeMillis())
                        date.text = getCurrentDate()
                        cityname.text = cityName.replaceFirstChar {
                            if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
                        }
                    }

                    changeImage(weatherCondition)
                } else {
                    Toast.makeText(this@MainActivity, "City not found or API error.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<WeatherApp>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Failed: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    // ------------------ 3. UI Animation / Background ------------------
    private fun changeImage(condition: String) {
        val (background, animation) = when (condition.lowercase(Locale.ROOT)) {
            "clear sky", "sunny", "clear" -> Pair(R.drawable.sunny_background, R.raw.sun)
            "partly clouds", "clouds", "overcast", "mist", "foggy" -> Pair(R.drawable.colud_background, R.raw.cloud)
            "light rain", "drizzle", "moderate rain", "showers", "heavy rain" -> Pair(R.drawable.rain_background, R.raw.rain)
            "light snow", "moderate snow", "heavy snow", "blizzard" -> Pair(R.drawable.snow_background, R.raw.snow)
            else -> Pair(R.drawable.sunny_background, R.raw.sun)
        }

        binding.root.setBackgroundResource(background)
        binding.lottieAnimationView.setAnimation(animation)
        binding.lottieAnimationView.playAnimation()
    }

    // ------------------ 4. Helper Functions ------------------
    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        sdf.timeZone = TimeZone.getDefault()
        return sdf.format(Date(timestamp * 1000))
    }

    private fun getDayName(timestamp: Long): String {
        val sdf = SimpleDateFormat("EEEE", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
