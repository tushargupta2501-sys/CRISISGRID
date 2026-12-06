
package com.crisisgrid.resources.repository;

import com.crisisgrid.resources.domain.Resource;
import com.crisisgrid.resources.domain.ResourceStatus;
import com.crisisgrid.resources.domain.ResourceType;
import com.crisisgrid.resources.repository.InMemoryResourceRepository;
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

class InMemoryResourceRepositoryConcurrencyTest {

    @Test
    void onlyOneRequestCanReserveTheSameResource() throws Exception {

        InMemoryResourceRepository repository =
                new InMemoryResourceRepository();

        Resource resource = Resource.register(
                "Concurrency Test Fire Truck",
                ResourceType.FIRE_TRUCK,
                21.1458,
                79.0882
        );

        repository.save(resource);

        int requestCount = 100;

        ExecutorService executor =
                Executors.newFixedThreadPool(20);

        CountDownLatch startSignal = new CountDownLatch(1);

        try {
            List<Future<Boolean>> results = new ArrayList<>();

            for (int i = 0; i < requestCount; i++) {

                Future<Boolean> result = executor.submit(() -> {
                    startSignal.await();

                    return repository.reserveIfAvailable(
                            resource.getId()
                    );
                });

                results.add(result);
            }

            startSignal.countDown();

            int successfulReservations = 0;

            for (Future<Boolean> result : results) {
                if (result.get(10, TimeUnit.SECONDS)) {
                    successfulReservations++;
                }
            }

            assertEquals(
                    1,
                    successfulReservations,
                    "Exactly one request should reserve the resource."
            );

            assertEquals(
                    ResourceStatus.RESERVED,
                    resource.getStatus()
            );

        } finally {
            executor.shutdownNow();

            assertTrue(
                    executor.awaitTermination(5, TimeUnit.SECONDS)
            );
        }
    }
}
