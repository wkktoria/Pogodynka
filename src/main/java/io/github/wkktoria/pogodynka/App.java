package io.github.wkktoria.pogodynka;

import com.formdev.flatlaf.FlatDarkLaf;
import io.github.wkktoria.pogodynka.application.port.in.GenerateReport;
import io.github.wkktoria.pogodynka.application.port.in.GetDefaultLocation;
import io.github.wkktoria.pogodynka.application.port.in.GetLanguage;
import io.github.wkktoria.pogodynka.application.port.in.GetWeather;
import io.github.wkktoria.pogodynka.application.port.in.SetDefaultLocation;
import io.github.wkktoria.pogodynka.application.port.in.SetLanguage;
import io.github.wkktoria.pogodynka.application.port.in.Translate;
import io.github.wkktoria.pogodynka.application.port.out.ApiKeyStore;
import io.github.wkktoria.pogodynka.application.port.out.PreferencesStore;
import io.github.wkktoria.pogodynka.application.port.out.ReportWriter;
import io.github.wkktoria.pogodynka.application.port.out.Translator;
import io.github.wkktoria.pogodynka.application.port.out.WeatherProvider;
import io.github.wkktoria.pogodynka.application.usecase.GenerateReportUseCase;
import io.github.wkktoria.pogodynka.application.usecase.GetDefaultLocationUseCase;
import io.github.wkktoria.pogodynka.application.usecase.GetLanguageUseCase;
import io.github.wkktoria.pogodynka.application.usecase.GetWeatherUseCase;
import io.github.wkktoria.pogodynka.application.usecase.SetDefaultLocationUseCase;
import io.github.wkktoria.pogodynka.application.usecase.SetLanguageUseCase;
import io.github.wkktoria.pogodynka.application.usecase.TranslateUseCase;
import io.github.wkktoria.pogodynka.domain.Language;
import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ApiProblemException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidApiKeyException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;
import io.github.wkktoria.pogodynka.domain.exception.MissingApiKeyException;
import io.github.wkktoria.pogodynka.infrastructure.i18n.ResourceBundleTranslator;
import io.github.wkktoria.pogodynka.infrastructure.preferences.JavaApiKeyStore;
import io.github.wkktoria.pogodynka.infrastructure.preferences.JavaPreferencesStore;
import io.github.wkktoria.pogodynka.infrastructure.report.OpenPdfReportWriter;
import io.github.wkktoria.pogodynka.infrastructure.ui.swing.ApiKeyPrompt;
import io.github.wkktoria.pogodynka.infrastructure.ui.swing.MainFrame;
import io.github.wkktoria.pogodynka.infrastructure.weather.OpenWeatherClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

public class App {
    private static final Logger LOGGER = LoggerFactory.getLogger(App.class);

    private App() {
    }

    public static void start() {
        try {
            FlatDarkLaf.setup();

            final PreferencesStore preferencesStore = new JavaPreferencesStore();
            final ApiKeyStore apiKeyStore = new JavaApiKeyStore();
            final Translator translator = new ResourceBundleTranslator();
            final ReportWriter reportWriter = new OpenPdfReportWriter();

            final GetLanguage getLanguage = new GetLanguageUseCase(preferencesStore);
            final Language language = getLanguage.execute();
            translator.setLanguage(language);
            LOGGER.info("Language set to: {}", language);
            final Translate translate = new TranslateUseCase(translator);

            final String envApiKey = System.getenv("WEATHER_API_KEY");
            final String trimmedEnvApiKey = envApiKey == null ? null : envApiKey.trim();
            final boolean hasEnvApiKey = trimmedEnvApiKey != null && !trimmedEnvApiKey.isEmpty();

            String apiKey = hasEnvApiKey ? trimmedEnvApiKey : apiKeyStore.getApiKey().orElse(null);
            if (apiKey == null) {
                apiKey = ApiKeyPrompt.ask(null, translate);
                if (apiKey == null) {
                    throw new MissingApiKeyException("Weather API key is missing");
                }
                apiKeyStore.setApiKey(apiKey);
            }

            final AtomicReference<String> apiKeyRef = new AtomicReference<>(apiKey);
            final WeatherProvider weatherProvider = new OpenWeatherClient(apiKeyRef::get);

            final GetWeather getWeather = new GetWeatherUseCase(weatherProvider);
            final SetDefaultLocation setDefaultLocation =
                    new SetDefaultLocationUseCase(weatherProvider, preferencesStore);
            final GetDefaultLocation getDefaultLocation = new GetDefaultLocationUseCase(preferencesStore);
            final SetLanguage setLanguage = new SetLanguageUseCase(preferencesStore, translator);
            final GenerateReport generateReport =
                    new GenerateReportUseCase(weatherProvider, translate, reportWriter);

            final Location defaultLocation = getDefaultLocation.execute();
            Weather initialWeather;
            try {
                initialWeather = getWeather.execute(defaultLocation);
            } catch (InvalidApiKeyException e) {
                if (hasEnvApiKey) {
                    throw e;
                }
                final String newApiKey = ApiKeyPrompt.ask(null, translate);
                if (newApiKey == null) {
                    throw e;
                }
                apiKeyStore.setApiKey(newApiKey);
                apiKeyRef.set(newApiKey);
                initialWeather = getWeather.execute(defaultLocation);
            }

            final Consumer<String> apiKeySetter = newApiKey -> {
                apiKeyStore.setApiKey(newApiKey);
                apiKeyRef.set(newApiKey);
            };

            final MainFrame frame = new MainFrame("Pogodynka", translate, getWeather, setDefaultLocation,
                    setLanguage, generateReport, apiKeySetter, initialWeather);
            frame.showFrame();
        } catch (MissingApiKeyException | ApiProblemException | InvalidLocationException
                 | InvalidApiKeyException e) {
            LOGGER.error(e.getLocalizedMessage());
            throw new RuntimeException(e);
        }
    }
}
