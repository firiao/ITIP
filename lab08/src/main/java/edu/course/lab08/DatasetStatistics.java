package edu.course.lab08;

/**
 * Профильная задача: сумма и среднее числового массива.
 */
public final class DatasetStatistics {

    private DatasetStatistics() {
    }

    /**
     * Считает сумму и среднее. Некорректная часть (null, пустой массив,
     * NaN или бесконечность) приводит к IllegalArgumentException.
     */
    public static PartStatistics summarize(double[] values) {
        if (values == null) {
            throw new IllegalArgumentException("Часть набора данных не может быть null");
        }
        if (values.length == 0) {
            throw new IllegalArgumentException("Часть набора данных не может быть пустой");
        }

        double sum = 0.0;
        for (double value : values) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Значение должно быть конечным числом: " + value);
            }
            sum += value;
        }
        return new PartStatistics(sum, sum / values.length);
    }
}
