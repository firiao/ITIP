package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/**
 * Пакетная обработка элементов: последовательно или через ExecutorService.
 *
 * <p>Переданный executor принадлежит вызывающему коду и внутри не завершается.
 */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        Objects.requireNonNull(inputs, "inputs не может быть null");
        Objects.requireNonNull(function, "function не может быть null");

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int index = 0; index < inputs.size(); index++) {
            T input = inputs.get(index);
            try {
                results.add(TaskResult.success(index, function.apply(input)));
            } catch (Exception error) {
                results.add(TaskResult.failure(index, error));
            }
        }
        return List.copyOf(results);
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        Objects.requireNonNull(inputs, "inputs не может быть null");
        Objects.requireNonNull(function, "function не может быть null");
        Objects.requireNonNull(executor, "executor не может быть null");

        List<Future<R>> futures = new ArrayList<>(inputs.size());
        for (int index = 0; index < inputs.size(); index++) {
            T input = inputs.get(index);
            Callable<R> task = () -> function.apply(input);
            futures.add(executor.submit(task));
        }

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        try {
            for (int index = 0; index < futures.size(); index++) {
                try {
                    R value = futures.get(index).get();
                    results.add(TaskResult.success(index, value));
                } catch (ExecutionException error) {
                    results.add(TaskResult.failure(index, asException(error.getCause())));
                }
            }
        } catch (InterruptedException error) {
            for (Future<R> future : futures) {
                if (!future.isDone()) {
                    future.cancel(true);
                }
            }
            throw error;
        }
        return List.copyOf(results);
    }

    /**
     * Дополнительная часть: вариант через CompletableFuture.
     * Executor по-прежнему принадлежит вызывающему коду и не завершается здесь.
     */
    public List<TaskResult<R>> processWithCompletableFuture(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) {
        Objects.requireNonNull(inputs, "inputs не может быть null");
        Objects.requireNonNull(function, "function не может быть null");
        Objects.requireNonNull(executor, "executor не может быть null");

        List<CompletableFuture<TaskResult<R>>> futures = new ArrayList<>(inputs.size());
        for (int index = 0; index < inputs.size(); index++) {
            int resultIndex = index;
            T input = inputs.get(index);
            futures.add(CompletableFuture.supplyAsync(
                    () -> applySafely(resultIndex, input, function), executor));
        }

        List<TaskResult<R>> results = new ArrayList<>(futures.size());
        for (CompletableFuture<TaskResult<R>> future : futures) {
            results.add(future.join());
        }
        return List.copyOf(results);
    }

    private static <T, R> TaskResult<R> applySafely(
            int index, T input, TaskFunction<T, R> function) {
        try {
            return TaskResult.success(index, function.apply(input));
        } catch (Exception error) {
            return TaskResult.failure(index, error);
        }
    }

    private static Exception asException(Throwable cause) {
        if (cause instanceof Exception exception) {
            return exception;
        }
        if (cause instanceof Error fatal) {
            throw fatal;
        }
        return new Exception("Задача завершилась с ошибкой", cause);
    }
}
