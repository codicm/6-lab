package assignment6;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

public class Worker implements Runnable {
    private static final Logger logger = Logger.getLogger(Worker.class.getName());
    private final SharedTaskQueue<Task> queue;
    private final List<String> results;
    private final BufferedWriter writer;
    private final ReentrantLock fileLock;

    public Worker(SharedTaskQueue<Task> queue, List<String> results, BufferedWriter writer, ReentrantLock fileLock) {
        this.queue = queue;
        this.results = results;
        this.writer = writer;
        this.fileLock = fileLock;
    }

    @Override
    public void run() {
        String tName = Thread.currentThread().getName();
        logger.info(tName + " started");
        try {
            while (true) {
                Task task;
                try {
                    task = queue.getTask();
                } catch (InterruptedException e) {
                    logger.warning(tName + " interrupted while waiting for task");
                    Thread.currentThread().interrupt();
                    break;
                }
                if (task == null) break; // queue closed and empty

                try {
                    String res = task.process();
                    results.add(res);

                    // write result to shared file safely
                    fileLock.lock();
                    try {
                        writer.write(res);
                        writer.newLine();
                        writer.flush();
                    } finally {
                        fileLock.unlock();
                    }

                    logger.info(tName + " completed task " + task.getId());
                } catch (InterruptedException e) {
                    logger.warning(tName + " interrupted during processing");
                    Thread.currentThread().interrupt();
                    break;
                } catch (IOException e) {
                    logger.severe(tName + " I/O error while writing result: " + e.getMessage());
                } catch (Exception e) {
                    logger.severe(tName + " unexpected error: " + e.getMessage());
                }
            }
        } finally {
            logger.info(tName + " exiting");
        }
    }
}
