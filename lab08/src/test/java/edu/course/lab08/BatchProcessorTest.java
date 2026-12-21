package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BatchProcessorTest {

    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    private static <R> void assertSuccess(TaskResult<R> result, int index, R value) {
        assertTrue(result.isSuccess(), "Ожидался успех для индекса " + index);
        assertEquals(index, result.index());
        assertEquals(value, result.value());
        assertNull(result.error());
    }

    private static void assertFailure(
            TaskResult<?> result,
            int index,
            Class<? extends Exception> errorType,
            String messagePart) {
        assertFalse(result.isSuccess(), "Ожидалась ошибка для индекса " + index);
        assertEquals(index, result.index());
        assertNull(result.value());
        assertInstanceOf(errorType, result.error());
        assertTrue(result.error().getMessage().contains(messagePart));
    }

    @Test
    void emptyInputProducesEmptyResultsForBothModes() throws Exception {
        List<Integer> empty = List.of();

        assertTrue(processor.processSequentially(empty, value -> value * 2).isEmpty());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processConcurrently(empty, value -> value * 2, executor).isEmpty());
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void processSequentiallyReturnsResultsInInputOrder() {
        BatchProcessor<String, Integer> stringProcessor = new BatchProcessor<>();

        List<TaskResult<Integer>> results = stringProcessor.processSequentially(
                List.of("java", "generics", "collections"), String::length);

        assertEquals(3, results.size());
        assertSuccess(results.get(0), 0, 4);
        assertSuccess(results.get(1), 1, 8);
        assertSuccess(results.get(2), 2, 11);
    }

    @Test
    void processSequentiallyCapturesErrorAndKeepsOtherResults() {
        BatchProcessor<String, Integer> stringProcessor = new BatchProcessor<>();
        TaskFunction<String, Integer> function = value -> {
            if (value.equals("bad")) {
                throw new IllegalStateException("сломанный элемент");
            }
            return value.length();
        };

        List<TaskResult<Integer>> results =
                stringProcessor.processSequentially(List.of("ok", "bad", "fine"), function);

        assertEquals(3, results.size());
        assertSuccess(results.get(0), 0, 2);
        assertFailure(results.get(1), 1, IllegalStateException.class, "сломанный элемент");
        assertSuccess(results.get(2), 2, 4);
    }

    @Test
    void processingDoesNotModifyInputList() throws Exception {
        List<Integer> input = new ArrayList<>(List.of(3, 1, 2));
        List<Integer> snapshot = List.copyOf(input);

        processor.processSequentially(input, value -> value * 10);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(input, value -> value * 10, executor);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        assertEquals(snapshot, input);
    }

    @Test
    void processConcurrentlyReturnsResultsInInputOrder() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(List.of(1, 2, 3, 4), value -> value * value, executor);

            assertFalse(executor.isShutdown());
            assertEquals(4, results.size());
            assertSuccess(results.get(0), 0, 1);
            assertSuccess(results.get(1), 1, 4);
            assertSuccess(results.get(2), 2, 9);
            assertSuccess(results.get(3), 3, 16);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void processConcurrentlyPreservesInputOrderWhenFirstTaskFinishesLast() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        CountDownLatch laterTasksDone = new CountDownLatch(2);
        TaskFunction<Integer, Integer> function = input -> {
            if (input == 0) {
                if (!laterTasksDone.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Другие задачи не успели завершиться");
                }
                return 100;
            }
            laterTasksDone.countDown();
            return input * 10;
        };

        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(List.of(0, 1, 2), function, executor);

            assertEquals(3, results.size());
            assertSuccess(results.get(0), 0, 100);
            assertSuccess(results.get(1), 1, 10);
            assertSuccess(results.get(2), 2, 20);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void processConcurrentlyCapturesOneErrorAndKeepsOtherResults() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        TaskFunction<Integer, Integer> function = input -> {
            if (input == 2) {
                throw new IOException("некорректное значение: " + input);
            }
            return input * 10;
        };

        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(List.of(1, 2, 3), function, executor);

            assertEquals(3, results.size());
            assertSuccess(results.get(0), 0, 10);
            assertFailure(results.get(1), 1, IOException.class, "некорректное значение: 2");
            assertSuccess(results.get(2), 2, 30);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void callerShutsDownExecutorAndProcessorLeavesItOpen() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(List.of(1, 2), value -> value + 1, executor);

            assertSuccess(results.get(0), 0, 2);
            assertSuccess(results.get(1), 1, 3);
            assertFalse(executor.isShutdown(),
                    "BatchProcessor не должен завершать чужой executor");
            assertEquals(42, executor.submit(() -> 42).get(5, TimeUnit.SECONDS));
        } finally {
            executor.shutdown();
        }

        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS),
                "Владелец обязан завершить executor");
    }

    @Test
    void profileDatasetPartsReturnSumAndAverageOrErrorInBothModes() throws Exception {
        BatchProcessor<double[], PartStatistics> statsProcessor = new BatchProcessor<>();
        TaskFunction<double[], PartStatistics> summarize = DatasetStatistics::summarize;
        List<double[]> parts = List.<double[]>of(
                new double[]{1.0, 2.0, 3.0},
                new double[]{},
                new double[]{4.0, 6.0},
                new double[]{Double.NaN, 1.0});

        List<TaskResult<PartStatistics>> sequential =
                statsProcessor.processSequentially(parts, summarize);

        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<TaskResult<PartStatistics>> concurrent;
        try {
            concurrent = statsProcessor.processConcurrently(parts, summarize, executor);
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        for (List<TaskResult<PartStatistics>> results : List.of(sequential, concurrent)) {
            assertEquals(4, results.size());
            assertSuccess(results.get(0), 0, new PartStatistics(6.0, 2.0));
            assertFailure(results.get(1), 1, IllegalArgumentException.class, "пустой");
            assertSuccess(results.get(2), 2, new PartStatistics(10.0, 5.0));
            assertFailure(results.get(3), 3, IllegalArgumentException.class, "конечным");
        }
    }

    @Test
    void interruptionIsPropagatedAndUnfinishedTasksAreCancelled() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch firstStarted = new CountDownLatch(1);
        CountDownLatch neverReleased = new CountDownLatch(1);
        CountDownLatch allowFirstToFinish = new CountDownLatch(1);
        AtomicBoolean firstInterrupted = new AtomicBoolean(false);
        AtomicBoolean secondStarted = new AtomicBoolean(false);

        TaskFunction<Integer, Integer> function = input -> {
            if (input == 0) {
                firstStarted.countDown();
                try {
                    neverReleased.await();
                } catch (InterruptedException error) {
                    firstInterrupted.set(true);
                    allowFirstToFinish.await();
                    throw error;
                }
                return 0;
            }
            secondStarted.set(true);
            return 1;
        };

        AtomicReference<Throwable> thrown = new AtomicReference<>();
        Thread caller = new Thread(() -> {
            try {
                processor.processConcurrently(List.of(0, 1), function, executor);
            } catch (Throwable error) {
                thrown.set(error);
            }
        }, "batch-caller");

        try {
            caller.start();
            assertTrue(firstStarted.await(5, TimeUnit.SECONDS), "Первая задача должна начаться");
            caller.interrupt();
            caller.join(5000);
        } finally {
            allowFirstToFinish.countDown();
            neverReleased.countDown();
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }

        assertFalse(caller.isAlive(), "Вызывающий поток должен завершиться после прерывания");
        assertInstanceOf(InterruptedException.class, thrown.get());
        assertTrue(firstInterrupted.get(), "Выполняющаяся задача должна получить interrupt");
        assertFalse(secondStarted.get(), "Ещё не начавшаяся задача должна быть отменена");
    }

    @Test
    void processWithCompletableFutureKeepsOrderErrorsAndLeavesExecutorOpen() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        TaskFunction<Integer, Integer> function = input -> {
            if (input == 0) {
                throw new IllegalArgumentException("ноль");
            }
            return input * 10;
        };

        try {
            assertTrue(processor
                    .processWithCompletableFuture(List.of(), function, executor)
                    .isEmpty());

            List<TaskResult<Integer>> results =
                    processor.processWithCompletableFuture(List.of(1, 0, 3), function, executor);

            assertFalse(executor.isShutdown());
            assertEquals(3, results.size());
            assertSuccess(results.get(0), 0, 10);
            assertFailure(results.get(1), 1, IllegalArgumentException.class, "ноль");
            assertSuccess(results.get(2), 2, 30);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void nullArgumentsAreRejected() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            assertThrows(NullPointerException.class,
                    () -> processor.processSequentially(null, value -> value));
            assertThrows(NullPointerException.class,
                    () -> processor.processSequentially(List.of(1), null));
            assertThrows(NullPointerException.class,
                    () -> processor.processConcurrently(null, value -> value, executor));
            assertThrows(NullPointerException.class,
                    () -> processor.processConcurrently(List.of(1), null, executor));
            assertThrows(NullPointerException.class,
                    () -> processor.processConcurrently(List.of(1), value -> value, null));
            assertThrows(NullPointerException.class,
                    () -> processor.processWithCompletableFuture(null, value -> value, executor));
            assertThrows(NullPointerException.class,
                    () -> processor.processWithCompletableFuture(List.of(1), null, executor));
            assertThrows(NullPointerException.class,
                    () -> processor.processWithCompletableFuture(List.of(1), value -> value, null));
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }
}
