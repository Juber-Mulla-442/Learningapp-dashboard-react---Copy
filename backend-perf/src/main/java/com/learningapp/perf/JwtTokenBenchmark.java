package com.learningapp.perf;

import com.learningapp.security.JwtSecretProvider;
import com.learningapp.security.JwtTokenProvider;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;

/**
 * Phase 4 - Testing, item 3: how long the token operations take.
 *
 * <p>Every authenticated request signs or verifies a token, so the cost of those two operations
 * sits in front of every endpoint. This benchmark measures them on their own, so a change that
 * makes the signing slower is visible rather than being hidden inside an end-to-end request.
 *
 * <p>The provider is built by hand rather than taken from the Spring context, so the benchmark
 * measures the cryptography and not the container.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class JwtTokenBenchmark {

    private static final String SECRET = "a-benchmark-signing-secret-that-is-long-enough";
    private static final String USERNAME = "benchmark-user";

    /**
     * The lifetime the provider is given. The provider reads it from a field the Spring
     * container normally fills, and it has to be set here as well, because a token that expires
     * immediately cannot be validated.
     */
    private static final long EXPIRATION_MILLIS = 24L * 60 * 60 * 1000;

    private JwtTokenProvider tokenProvider;
    private String token;

    @Setup
    public void setUp() throws Exception {
        JwtSecretProvider secretProvider = new JwtSecretProvider(SECRET, ".jwt-secret-benchmark");
        tokenProvider = new JwtTokenProvider(secretProvider);
        setExpiration(tokenProvider, EXPIRATION_MILLIS);
        token = tokenProvider.generateToken(USERNAME);
    }

    /**
     * Fills in the lifetime that the container would otherwise supply.
     */
    private void setExpiration(JwtTokenProvider provider, long expirationMillis) throws Exception {
        java.lang.reflect.Field field = JwtTokenProvider.class.getDeclaredField("expirationTime");
        field.setAccessible(true);
        field.set(provider, expirationMillis);
    }

    /**
     * Signing a token. This happens once per sign in.
     */
    @Benchmark
    public void generateToken(Blackhole blackhole) {
        blackhole.consume(tokenProvider.generateToken(USERNAME));
    }

    /**
     * Verifying a token. This happens on every authenticated request, so it is the operation that
     * matters most under load.
     */
    @Benchmark
    public void validateToken(Blackhole blackhole) {
        blackhole.consume(tokenProvider.validateToken(token, USERNAME));
    }

    /**
     * Reading the subject out of a token. The filter does this on every request as well.
     */
    @Benchmark
    public void extractUsername(Blackhole blackhole) {
        blackhole.consume(tokenProvider.extractUsername(token));
    }
}
