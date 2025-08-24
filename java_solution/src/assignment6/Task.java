package assignment6;

import java.util.concurrent.ThreadLocalRandom;

public class Task {
    private final int id;
    private final String payload;

    public Task(int id, String payload) {
        this.id = id;
        this.payload = payload;
    }

    public int getId() {
        return id;
    }

    public String getPayload() {
        return payload;
    }

    // Simulate work by sleeping a random amount of time
    public String process() throws InterruptedException {
        int workMs = ThreadLocalRandom.current().nextInt(100, 501);
        Thread.sleep(workMs);
        return "Task " + id + " processed by " + Thread.currentThread().getName() + " payload=" + payload + " (work " + workMs + "ms)";
    }
}
