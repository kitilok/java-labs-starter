
package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    private final BatchProcessor<Integer, Integer> processor =
            new BatchProcessor<>();

    @Test
    void sequentialProcessingTest() {
        List<TaskResult<Integer>> results =
                processor.processSequentially(
                        List.of(1, 2, 3),
                        x -> x * 10
                );

        assertEquals(List.of(10, 20, 30),
                results.stream().map(TaskResult::value).toList());
    }

    @Test
    void sequentialErrorTest() {
        List<TaskResult<Integer>> results =
                processor.processSequentially(
                        List.of(1, 2, 3),
                        x -> {
                            if (x == 2) {
                                throw new IllegalArgumentException("Invalid");
                            }
                            return x * 10;
                        }
                );

        assertTrue(results.get(0).isSuccess());
        assertFalse(results.get(1).isSuccess());
        assertTrue(results.get(2).isSuccess());
        assertEquals(1, results.get(1).index());
    }

    @Test
    void concurrentProcessingTest() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(
                            List.of(1, 2, 3),
                            x -> x * 10,
                            executor
                    );

            assertEquals(List.of(10, 20, 30),
                    results.stream().map(TaskResult::value).toList());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentOrderTest() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch secondFinished = new CountDownLatch(1);

        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(
                            List.of(1, 2),
                            x -> {
                                if (x == 1) {
                                    secondFinished.await();
                                } else {
                                    secondFinished.countDown();
                                }
                                return x * 10;
                            },
                            executor
                    );

            assertEquals(List.of(10, 20),
                    results.stream().map(TaskResult::value).toList());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentErrorTest() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(
                            List.of(1, 2, 3),
                            x -> {
                                if (x == 2) {
                                    throw new IllegalArgumentException("Invalid");
                                }
                                return x * 10;
                            },
                            executor
                    );

            assertTrue(results.get(0).isSuccess());
            assertFalse(results.get(1).isSuccess());
            assertTrue(results.get(2).isSuccess());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void emptyInputTest() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            assertTrue(processor.processSequentially(
                    List.of(), x -> x).isEmpty());

            assertTrue(processor.processConcurrently(
                    List.of(), x -> x, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void inputIsNotChangedTest() throws InterruptedException {
        List<Integer> input = new ArrayList<>(List.of(1, 2, 3));
        List<Integer> original = new ArrayList<>(input);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            processor.processSequentially(input, x -> x * 2);
            processor.processConcurrently(input, x -> x * 2, executor);

            assertEquals(original, input);
        } finally {
            executor.shutdown();
        }
    }
}
