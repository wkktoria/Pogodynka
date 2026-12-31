# Pogodynka

Pogodynka is a desktop weather application written in Java. It fetches current weather data from
the [OpenWeatherMap API](https://openweathermap.org/current) for a given location, supports multiple
languages, and generates PDF weather reports.

![Demo of application](demo.png)

## Features

- Current weather conditions by city name: temperature, humidity, wind speed and pressure
- Configurable default location (saved between sessions)
- Multilingual interface: English, Polish and Russian
- PDF weather report generation to a chosen file location
- Dark theme powered by FlatLaf
- Layered hexagonal architecture with domain, application ports/use cases and infrastructure adapters

## Demo

See the sample output in [demo-report.pdf](demo-report.pdf).

## Requirements

- [JDK 21](https://www.oracle.com/java/technologies/downloads/#jdk21) or newer
- Your own [OpenWeatherMap](https://home.openweathermap.org/users/sign_up) API key
- A graphical desktop environment (Swing)

## Build

Pogodynka uses the included Maven wrapper, so no separate Maven installation is required.

```shell
./mvnw clean package
```

On Windows:

```powershell
.\mvnw.cmd clean package
```

The build creates `target/pogodynka-1.1.0-jar-with-dependencies.jar`.

## Run

Launch the packaged jar:

```shell
java -jar target/pogodynka-1.1.0-jar-with-dependencies.jar
```

The API key is resolved in this order:

1. `WEATHER_API_KEY` environment variable
2. The key saved in the application preferences
3. A first-run prompt; the entered key is saved and reused on later launches

You can also set `WEATHER_API_KEY` explicitly before launching:

Unix:

```shell
export WEATHER_API_KEY="YOUR_API_KEY"
java -jar target/pogodynka-1.1.0-jar-with-dependencies.jar
```

PowerShell:

```powershell
$env:WEATHER_API_KEY="YOUR_API_KEY"
java -jar target\pogodynka-1.1.0-jar-with-dependencies.jar
```

> [!WARNING]
> `WEATHER_API_KEY` takes precedence over the stored key. The application exits if no API key is
> provided or if the API key is invalid.

The default location, selected language, API key and other preferences are stored using the standard
Java `Preferences` API. Use **Settings → Configure API Key** to change the saved key at runtime.

## Test

```shell
./mvnw test
```

Tests use fakes and local HTTP servers, so they do not require an API key or access to the live
OpenWeatherMap API.

## Project Structure

```text
src/main/java/io/github/wkktoria/pogodynka/
├── App.java                 # Composition root: wires adapters, use cases and UI
├── Pogodynka.java           # Application entry point
├── domain/                  # Domain model (Weather, Location, Language) and exceptions
├── application/
│   ├── port/in/             # Use-case ports consumed by the UI
│   ├── port/out/            # Ports implemented by infrastructure adapters
│   └── usecase/             # Use-case implementations
└── infrastructure/
    ├── weather/             # OpenWeatherMap HTTP client
    ├── preferences/         # Java Preferences storage adapter
    ├── i18n/                # ResourceBundle translator
    ├── report/              # OpenPDF report writer
    └── ui/swing/            # Swing user interface
```

Dependencies point inward: the domain has no framework dependencies, the application layer depends
only on the domain and its own ports, and infrastructure adapters depend on the application ports.
