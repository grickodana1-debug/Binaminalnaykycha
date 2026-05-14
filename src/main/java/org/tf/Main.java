package org.tf;

import org.tf.binomialheap.BinomialHeap;
import org.tf.binomialheap.Node;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class Main {

    public static void main(String[] args) {

        BinomialHeap<Integer> binomialHeap = new BinomialHeap<>();

        // 1. Создание массива из 10000 случайных чисел
        int count1 = 10000;
        int[] array = ArrayGenerator.generate(count1, 0, 1000000);

        List<Node<Integer>> nodes = new ArrayList<>();

        // статистика добавления
        int[] operationsInsertStatistics = new int[count1];
        long[] nanoInsertStatistics = new long[count1];

        // 2. Добавление элементов
        for (int i = 0; i < array.length; ++i) {

            long start = System.nanoTime();

            nodes.add(
                    binomialHeap.insert(array[i], array[i])
            );

            long end = System.nanoTime();

            nanoInsertStatistics[i] = end - start;

            operationsInsertStatistics[i] =
                    BinomialHeap.getOperations();

            BinomialHeap.setOperations(0);
        }

        // 3. Поиск 100 случайных элементов
        int countFind = 100;

        int[] operationsFindStatistics =
                new int[countFind];

        long[] nanoFindStatistics =
                new long[countFind];

        Random findRandom = new Random();

        for (int i = 0; i < countFind; ++i) {

            int value =
                    array[findRandom.nextInt(array.length)];

            long start = System.nanoTime();

            Node<Integer> found =
                    binomialHeap.find(value);

            long end = System.nanoTime();

            nanoFindStatistics[i] = end - start;

            operationsFindStatistics[i] =
                    BinomialHeap.getOperations();

            BinomialHeap.setOperations(0);

            if (found == null) {
                System.out.println(
                        "Элемент не найден: " + value
                );
            }
        }

        // 4. Удаление 1000 случайных элементов
        int countDelete = 1000;

        int[] operationsDeleteStatistics =
                new int[countDelete];

        long[] nanoDeleteStatistics =
                new long[countDelete];

        Random random = new Random();

        for (int i = 0; i < countDelete; ++i) {

            Node<Integer> randomNode =
                    nodes.get(random.nextInt(nodes.size()));

            nodes.remove(randomNode);

            long start = System.nanoTime();

            binomialHeap.delete(randomNode);

            long end = System.nanoTime();

            nanoDeleteStatistics[i] = end - start;

            operationsDeleteStatistics[i] =
                    BinomialHeap.getOperations();

            BinomialHeap.setOperations(0);
        }

        // сохранение статистики
        saveToCSV(
                "operations.csv",
                operationsInsertStatistics,
                operationsFindStatistics,
                operationsDeleteStatistics
        );

        // вывод статистики операций
        System.out.println();
        System.out.println("СРЕДНЕЕ КОЛ-ВО ОПЕРАЦИЙ");

        System.out.println(
                "Добавление: " +
                        Arrays.stream(operationsInsertStatistics).sum()
                                / operationsInsertStatistics.length
        );

        System.out.println(
                "Поиск: " +
                        Arrays.stream(operationsFindStatistics).sum()
                                / operationsFindStatistics.length
        );

        System.out.println(
                "Удаление: " +
                        Arrays.stream(operationsDeleteStatistics).sum()
                                / operationsDeleteStatistics.length
        );

        // вывод статистики времени
        System.out.println();
        System.out.println("СРЕДНЕЕ ВРЕМЯ (наносекунды)");

        System.out.println(
                "Добавление: " +
                        Arrays.stream(nanoInsertStatistics).sum()
                                / nanoInsertStatistics.length
        );

        System.out.println(
                "Поиск: " +
                        Arrays.stream(nanoFindStatistics).sum()
                                / nanoFindStatistics.length
        );

        System.out.println(
                "Удаление: " +
                        Arrays.stream(nanoDeleteStatistics).sum()
                                / nanoDeleteStatistics.length
        );
    }


    public static void saveToCSV(
            String pathName,
            int[]... arrays
    ) {

        try (
                BufferedWriter bufferedWriter =
                        new BufferedWriter(
                                new FileWriter(pathName)
                        )
        ) {

            bufferedWriter.write(
                    "Insert;Find;Delete"
            );

            bufferedWriter.newLine();

            int i = 0;

            while (true) {

                StringBuilder line =
                        new StringBuilder();

                boolean flag = false;

                for (int j = 0; j < arrays.length; ++j) {

                    if (i < arrays[j].length) {

                        line.append(arrays[j][i]);

                        flag = true;
                    }

                    if (j != arrays.length - 1) {
                        line.append(";");
                    }
                }

                if (!flag) {
                    break;
                }

                bufferedWriter.write(line.toString());
                bufferedWriter.newLine();

                ++i;
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}