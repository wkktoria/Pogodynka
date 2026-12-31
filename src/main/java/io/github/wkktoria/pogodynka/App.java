package io.github.wkktoria.pogodynka;

import com.formdev.flatlaf.FlatDarkLaf;
import io.github.wkktoria.pogodynka.application.port.in.GenerateReport;
import io.github.wkktoria.pogodynka.application.port.in.GetDefaultLocation;
import io.github.wkktoria.pogodynka.application.port.in.GetLanguage;
import io.github.wkktoria.pogodynka.application.port.in.GetWeather;
import io.github.wkktoria.pogodynka.application.port.in.SetDefaultLocation;
import io.github.wkktoria.pogodynka.application.port.in.SetLanguage;
import io.github.wkktoria.pogodynka.application.port.in.Translate;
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
import io.github.wkktoria.pogodynka.infrastructure.preferences.JavaPreferencesStore;
import io.github.wkktoria.pogodynka.infrastructure.report.OpenPdfReportWriter;
import io.github.wkktoria.pogodynka.infrastructure.ui.swing.MainFrame;
import io.github.wkktoria.pogodynka.infrastructure.weather.OpenWeatherClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class App {
    private static final Logger LOGGER = LoggerFactory.getLogger(App.class);

    private App() {
    }

    public static void start() {
        try {
            final WeatherProvider weatherProvider = new OpenWeatherClient();
            final PreferencesStore preferencesStore = new JavaPreferencesStore();
            final Translator translator = new ResourceBundleTranslator();
            final ReportWriter reportWriter = new OpenPdfReportWriter();

            final GetWeather getWeather = new GetWeatherUseCase(weatherProvider);
            final SetDefaultLocation setDefaultLocation =
                    new SetDefaultLocationUseCase(weatherProvider, preferencesStore);
            final GetDefaultLocation getDefaultLocation = new GetDefaultLocationUseCase(preferencesStore);
            final SetLanguage setLanguage = new SetLanguageUseCase(preferencesStore, translator);
            final GetLanguage getLanguage = new GetLanguageUseCase(preferencesStore);
            final Translate translate = new TranslateUseCase(translator);
            final GenerateReport generateReport =
                    new GenerateReportUseCase(weatherProvider, translate, reportWriter);

            final Language language = getLanguage.execute();
            translator.setLanguage(language);
            LOGGER.info("Language set to: {}", language);

            final Location defaultLocation = getDefaultLocation.execute();
            final Weather initialWeather = getWeather.execute(defaultLocation);

            FlatDarkLaf.setup();
            final MainFrame frame = new MainFrame("Pogodynka", translate, getWeather, setDefaultLocation,
                    setLanguage, generateReport, initialWeather);
            frame.showFrame();
        } catch (MissingApiKeyException | ApiProblemException | InvalidLocationException
                 | InvalidApiKeyException e) {
            LOGGER.error(e.getLocalizedMessage());
            throw new RuntimeException(e);
        }
    }
}
