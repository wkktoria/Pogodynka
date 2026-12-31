package io.github.wkktoria.pogodynka.infrastructure.weather;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import io.github.wkktoria.pogodynka.application.port.out.WeatherProvider;
import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ApiProblemException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidApiKeyException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;
import io.github.wkktoria.pogodynka.domain.exception.MissingApiKeyException;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.List;
import java.util.function.Supplier;

public class OpenWeatherClient implements WeatherProvider {
    private static final String API_URL = "https://api.openweathermap.org/data/2.5/weather";
    private static final String IMAGE_URL = "https://openweathermap.org/img/wn/%s.png";

    private final Supplier<String> apiKeySupplier;
    private final String baseUrl;
    private final OkHttpClient client;
    private final Gson gson;

    public OpenWeatherClient(final String apiKey) throws MissingApiKeyException {
        this(requireApiKey(apiKey), API_URL);
    }

    public OpenWeatherClient(final Supplier<String> apiKeySupplier) {
        this(apiKeySupplier, API_URL);
    }

    OpenWeatherClient(final String apiKey, final String baseUrl) throws MissingApiKeyException {
        this(requireApiKey(apiKey), baseUrl);
    }

    OpenWeatherClient(final Supplier<String> apiKeySupplier, final String baseUrl) {
        this(apiKeySupplier, baseUrl, new OkHttpClient(), new Gson());
    }

    OpenWeatherClient(final Supplier<String> apiKeySupplier, final String baseUrl,
                      final OkHttpClient client, final Gson gson) {
        this.apiKeySupplier = apiKeySupplier;
        this.baseUrl = baseUrl;
        this.client = client;
        this.gson = gson;
    }

    private static Supplier<String> requireApiKey(final String apiKey) throws MissingApiKeyException {
        if (apiKey == null || apiKey.isBlank()) {
            throw new MissingApiKeyException("Weather API key is missing");
        }
        return () -> apiKey;
    }

    @Override
    public Weather getWeather(final Location location)
            throws ApiProblemException, InvalidLocationException, InvalidApiKeyException {
        final String apiKey = apiKeySupplier.get();
        if (apiKey == null || apiKey.isBlank()) {
            throw new InvalidApiKeyException("Provided API key is invalid");
        }

        final HttpUrl url = HttpUrl.parse(baseUrl);
        if (url == null) {
            throw new ApiProblemException("Invalid weather API URL");
        }

        final HttpUrl requestUrl = url.newBuilder()
                .addQueryParameter("q", location.value())
                .addQueryParameter("units", "metric")
                .addQueryParameter("appid", apiKey)
                .build();
        final Request request = new Request.Builder().url(requestUrl).build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throwError(response.code());
            }
            if (response.body() == null) {
                throw new ApiProblemException("Empty response from weather API");
            }

            final OpenWeatherResponse apiResponse;
            try {
                apiResponse = gson.fromJson(response.body().string(), OpenWeatherResponse.class);
            } catch (JsonParseException e) {
                throw new ApiProblemException("Unable to parse weather data");
            }

            if (apiResponse == null) {
                throw new ApiProblemException("Empty response from weather API");
            }
            if (apiResponse.cod != null && apiResponse.cod != 200) {
                throwError(apiResponse.cod);
            }
            return mapWeather(apiResponse);
        } catch (IOException e) {
            throw new ApiProblemException("Unable to get weather data from API");
        }
    }

    private void throwError(final int code)
            throws ApiProblemException, InvalidLocationException, InvalidApiKeyException {
        if (code == 401) {
            throw new InvalidApiKeyException("Provided API key is invalid");
        }
        if (code == 404) {
            throw new InvalidLocationException("Unable to find weather data for given location");
        }
        throw new ApiProblemException("Unable to get data from API, code: " + code);
    }

    private Weather mapWeather(final OpenWeatherResponse apiResponse) throws ApiProblemException {
        if (apiResponse.name == null || apiResponse.name.isBlank()
                || apiResponse.main == null
                || apiResponse.weather == null || apiResponse.weather.isEmpty()
                || apiResponse.weather.getFirst().icon == null) {
            throw new ApiProblemException("Incomplete response from weather API");
        }

        final Location location = new Location(apiResponse.name);
        final String imageSource = String.format(IMAGE_URL, apiResponse.weather.getFirst().icon);
        final Double windSpeed = apiResponse.wind == null ? null : apiResponse.wind.speed;

        return new Weather(
                location,
                imageSource,
                apiResponse.main.feelsLike,
                apiResponse.main.humidity,
                windSpeed,
                apiResponse.main.pressure
        );
    }

    private static final class OpenWeatherResponse {
        @SerializedName("name")
        String name;
        @SerializedName("main")
        MainData main;
        @SerializedName("wind")
        WindData wind;
        @SerializedName("weather")
        List<WeatherCondition> weather;
        @SerializedName("cod")
        Integer cod;
    }

    private static final class MainData {
        @SerializedName("feels_like")
        Double feelsLike;
        @SerializedName("humidity")
        Integer humidity;
        @SerializedName("pressure")
        Integer pressure;
    }

    private static final class WindData {
        @SerializedName("speed")
        Double speed;
    }

    private static final class WeatherCondition {
        @SerializedName("icon")
        String icon;
    }
}
