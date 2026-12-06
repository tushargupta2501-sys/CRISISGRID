
package com.crisisgrid.responder.repository;

import com.crisisgrid.responder.domain.Responder;
import com.crisisgrid.responder.domain.ResponderStatus;
import com.crisisgrid.responder.domain.ResponderType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryResponderRepositoryConcurrencyTest {

    @Test
    void onlyOneRequestCanAssignTheSameResponder() throws Exception {

        InMemoryResponderRepository repository =
                new InMemoryResponderRepository();

        Responder responder = Responder.register(
                "Concurrency Test Firefighter",
                ResponderType.FIREFIGHTER,
                "9876543210"
        );

        repository.save(responder);

        int requestCount = 100;

        ExecutorService executor =
                Executors.newFixedThreadPool(20);

        CountDownLatch startSignal = new CountDownLatch(1);

        try {
            List<Future<Boolean>> results = new ArrayList<>();

            for (int i = 0; i < requestCount; i++) {

                Future<Boolean> result = executor.submit(() -> {
                    startSignal.await();

                    return repository.assignIfAvailable(
                            responder.getId()
                    );
                });

                results.add(result);
            }

            startSignal.countDown();

            int successfulAssignments = 0;

            for (Future<Boolean> result : results) {
                if (result.get(10, TimeUnit.SECONDS)) {
                    successfulAssignments++;
                }
            }

            assertEquals(
                    1,
                    successfulAssignments,
                    "Exactly one request should assign the responder."
            );

            assertEquals(
                    ResponderStatus.ASSIGNED,
                    responder.getStatus()
            );

        } finally {
            executor.shutdownNow();

            assertTrue(
                    executor.awaitTermination(5, TimeUnit.SECONDS)
            );
        }
    }
}
