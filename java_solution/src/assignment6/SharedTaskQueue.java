package assignment6;

import java.util.LinkedList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A simple thread-safe task queue implemented with ReentrantLock and Condition.
 * getTask() blocks until a task is available or the queue has been closed.
 */
public class SharedTaskQueue<T> {
    private final LinkedList<T> queue = new LinkedList<>();
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();
    private boolean closed = false;

    public void addTask(T task) {
        lock.lock();
        try {
            if (closed) throw new IllegalStateException("Queue is closed");
            queue.addLast(task);
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
    }

    public T getTask() throws InterruptedException {
        lock.lock();
        try {
            while (queue.isEmpty() && !closed) {
                notEmpty.await();
            }
            if (!queue.isEmpty()) {
                return queue.removeFirst();
            }
            return null; // closed and empty
        } finally {
            lock.unlock();
        }
    }

    public void closeQueue() {
        lock.lock();
        try {
            closed = true;
            notEmpty.signalAll();
        } finally {
            lock.unlock();
        }
    }
}
