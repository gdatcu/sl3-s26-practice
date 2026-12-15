package ro.hapible.perf;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Curs 26, 4.6: acelasi scenariu ca in JMeter (Login -> Profil cu token -> Lista joburi -> Detalii job), scris ca cod.
 *
 * Rulare:
 *   mvn gatling:test -Dpass=PAROLA -Dusers=5 -Dramp=30 -Dduration=60
 * Parola NU este in cod: vine din -Dpass sau din variabila de mediu HAPIBLE_PASS.
 */
public class HapibleLoadSimulation extends Simulation {

    // --- Parametri (aceleasi nume ca in JMeter: users, ramp, duration) ---
    private static final int USERS = Integer.getInteger("users", 5);
    private static final int RAMP_SEC = Integer.getInteger("ramp", 30);
    private static final int DURATION_SEC = Integer.getInteger("duration", 60);
    private static final String PASS = System.getProperty("pass", System.getenv("HAPIBLE_PASS"));

    // --- Configurare globala (echivalentul "HTTP Request Defaults" din JMeter) ---
    private final HttpProtocolBuilder httpProtocol = http
            .baseUrl("https://apps.qualiadept.eu/hapible/api")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json")
            .userAgentHeader("SL3-S26-Gatling");

    // --- Date de test (echivalentul "CSV Data Set Config") ---
    private final FeederBuilder<String> users = csv("data/users.csv").circular();

    // --- Scenariul unui candidat ---
    private final ScenarioBuilder candidat = scenario("Candidat: login -> profil -> joburi -> detalii")
            .feed(users)
            .exec(session -> session.set("pass", PASS))
            .exec(
                http("POST /auth")
                    .post("/auth")
                    .body(StringBody("{\"username\":\"#{username}\",\"password\":\"#{pass}\"}"))
                    .check(status().is(200))
                    .check(jsonPath("$.token").saveAs("authToken"))   // corelare (JSON Extractor)
            )
            .exec(
                // Endpoint protejat: token-ul merge in header (HTTP Header Manager in JMeter).
                // GET /jobs de mai jos este public, deci acolo NU trimitem token-ul.
                http("GET /users (profil, cu token)")
                    .get("/users")
                    .header("Authorization", "Bearer #{authToken}")
                    .check(status().is(200))
                    // prinde bug-ul din dec. 2026: login-ul spunea "candidate", in DB rolul era gol
                    .check(jsonPath("$.role").is("candidate"))
            )
            .during(Duration.ofSeconds(DURATION_SEC)).on(
                exec(
                    http("GET /jobs (lista)")
                        .get("/jobs")
                        .queryParam("page", session -> 1 + (int) (Math.random() * 5))
                        .queryParam("per_page", 10)
                        .check(status().is(200))
                        .check(jsonPath("$.items[*].id").findRandom().saveAs("jobId"))
                )
                .pause(Duration.ofSeconds(2), Duration.ofSeconds(5))   // think time 2-5 s
                .exec(
                    http("GET /jobs?id (detalii)")
                        .get("/jobs")
                        .queryParam("id", "#{jobId}")
                        .check(status().is(200))
                        .check(jsonPath("$.id").isEL("#{jobId}"))
                )
                .pause(Duration.ofSeconds(2), Duration.ofSeconds(5))
            );

    {
        if (PASS == null || PASS.isBlank()) {
            throw new IllegalStateException("Lipseste parola: ruleaza cu -Dpass=... sau seteaza HAPIBLE_PASS");
        }
        setUp(
            candidat.injectOpen(rampUsers(USERS).during(Duration.ofSeconds(RAMP_SEC)))   // open model
        )
        .protocols(httpProtocol)
        .assertions(                                                                       // KPI-urile din 4.3
            global().responseTime().percentile(95.0).lt(3000),
            global().failedRequests().percent().is(0.0)
        );
    }
}
