package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Подготовительная часть: три Callable<Integer> через фиксированный пул из двух потоков.
 */
public final class CallablePreparation {

    private CallablePreparation() {
    }

    /**
     * Отправляет задачи в порядке 10, 20, 30, собирает Future в том же порядке
     * и гарантированно завершает созданный executor в finally.
     */
    public static List<Integer> runPreparedTasks() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Callable<Integer>> tasks = List.of(
                    () -> 10,
                    () -> 20,
                    () -> 30);

            List<Future<Integer>> futures = new ArrayList<>(tasks.size());
            for (Callable<Integer> task : tasks) {
                futures.add(executor.submit(task));
            }

            List<Integer> results = new ArrayList<>(futures.size());
            for (Future<Integer> future : futures) {
                try {
                    results.add(future.get());
                } catch (ExecutionException error) {
                    throw new IllegalStateException(
                            "Подготовительная задача завершилась с ошибкой", error);
                }
            }
            return List.copyOf(results);
        } finally {
            executor.shutdown();
        }
    }
}
