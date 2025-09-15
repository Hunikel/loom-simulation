package com.santo.loom.simulation;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class LoomSimulation extends Simulation {

    HttpProtocolBuilder httpProtocol = http
        .baseUrl("http://localhost:8080") // Changez pour l'autre port
        .acceptHeader("application/json");

    // Scénario: 100 utilisateurs qui arrivent tous en même temps
    ScenarioBuilder scn = scenario("Test Charge Loom")
        .exec(http("blocking_request")
            .get("/api/blocking/100") // Délai de 100ms
            .check(status().is(200))
        );

    {
        setUp(
            scn.injectOpen(atOnceUsers(100))
        ).protocols(httpProtocol);
    }
}