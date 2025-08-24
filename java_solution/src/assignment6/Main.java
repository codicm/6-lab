package assignment6;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        // Simple CLI args: [numWorkers] [numTasks]
        int numWorkers = 4;
        int numTasks = 20;
        if (args.length >= 1) {
            try { numWorkers = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }
        if (args.length >= 2) {
            try { numTasks = Integer.parseInt(args[1]); } catch (NumberFormatException ignored) {}
        }

        // simple console logging config
        ConsoleHandler ch = new ConsoleHandler();
        ch.setLevel(Level.INFO);
        logger.addHandler(ch);
        logger.setLevel(Level.INFO);

        SharedTaskQueue<Task> queue = new SharedTaskQueue<>();
        List<String> results = Collections.synchronizedList(new ArrayList<>());
        ReentrantLock fileLock = new ReentrantLock();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("results.txt"))) {
            ExecutorService executor = Executors.newFixedThreadPool(numWorkers);
            for (int i = 0; i < numWorkers; i++) {
                executor.submit(new Worker(queue, results, writer, fileLock));
            }

            // add tasks
            for (int i = 1; i <= numTasks; i++) {
                queue.addTask(new Task(i, "RideRequest-" + i));
            }

            // signal no more tasks
            queue.closeQueue();

            // wait for workers to finish
            executor.shutdown();
            try {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                logger.warning("Main interrupted while awaiting termination");
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }

            logger.info("All workers finished. Results count: " + results.size());
            for (String r : results) System.out.println(r);

        } catch (IOException e) {
            logger.severe("Failed to open results file: " + e.getMessage());
        }
    }
}
