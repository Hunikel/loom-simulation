package com.santo.loom.controller;

import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.CompletableFuture;

@RestController
public class DemoController {

    private final RestTemplate restTemplate = new RestTemplate();

    // SCENARIO 1: Tâche bloquante simulée
    @GetMapping("api/blocking/{delay}")
    public String blockingTask(@PathVariable int delay) throws InterruptedException {
        Thread.sleep(delay);
        return "Bloqué pendant " + delay + "ms sur le thread : " + Thread.currentThread();
    }

    // SCENARIO 2: Tâche CPU (ATTENTION: Ne pas faire ça en prod!)
    @GetMapping("api/cpu/{n}")
    public long cpuTask(@PathVariable int n) {
        long result = calculateFibonacci(n);
        return result;
    }
    private long calculateFibonacci(int n) {
        if (n <= 1) return n;
        return calculateFibonacci(n - 1) + calculateFibonacci(n - 2);
    }

    // SCENARIO 3: Appel service externe (de manière synchrone, mais non-bloquante grâce aux VThreads)
    @GetMapping("api/users/{id}")
    public String getUser(@PathVariable int id) {
        String url = "https://jsonplaceholder.typicode.com/users/" + id;
        // Cet appel est "bloquant" pour le code, mais le virtual thread est libéré pendant l'I/O réseau.
        return restTemplate.getForObject(url, String.class);
    }

    // BONUS: Utilisation de @Async avec des virtual threads
    @Async // Cet appel sera exécuté sur un virtual thread séparé
    @GetMapping("api/async/{delay}")
    public CompletableFuture<String> asyncTask(@PathVariable int delay) throws InterruptedException {
        Thread.sleep(delay);
        return CompletableFuture.completedFuture("Tâche async terminée après " + delay + "ms sur le thread : " + Thread.currentThread());
    }
}