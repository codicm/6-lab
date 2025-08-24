Title: Concurrency and Exception Handling in Java and Go
Author: Sandra Luwedde
Institution: [Your Institution]
Course: [Course Name]
Instructor: [Instructor Name]
Date: [Date]


Abstract

This short report (1–2 pages) summarizes the concurrency models and error/exception handling techniques used in the Java and Go implementations of the Assignment 6 multi-threaded data processing system. It explains the synchronization primitives, shutdown and error-management strategies used in each language implementation, compares the models, and lists references in APA 7 format.


Java Implementation

Concurrency techniques used
- Thread model: The Java implementation uses an ExecutorService (fixed thread pool) to manage worker threads. Worker tasks are Runnable instances submitted to the executor, which schedules and runs them on JVM threads.
- Shared queue: A custom `SharedTaskQueue<T>` is implemented using `java.util.LinkedList` protected by a `ReentrantLock` and a `Condition` (`notEmpty`). `addTask()` signals waiting workers; `getTask()` waits on the condition while the queue is empty.
- Output synchronization: A `ReentrantLock` guards writes to a shared `BufferedWriter` (results file) to prevent interleaved writes.
- Thread termination: The queue supports a `closeQueue()` method that sets a flag and signals all waiting threads; `getTask()` returns `null` when the queue is closed and empty, which signals workers to exit. `ExecutorService.shutdown()` and `awaitTermination()` ensure orderly termination.

Exception and error handling
- Checked exceptions: Operations that may fail (file I/O) are surrounded by try-catch blocks. `IOException` from file operations and `InterruptedException` from blocking calls are explicitly handled.
- Interruption handling: Worker threads catch `InterruptedException`, re-set the interrupt flag (`Thread.currentThread().interrupt()`), and break their processing loop to allow graceful shutdown.
- Logging: `java.util.logging` is used to log lifecycle events and errors (thread start, completion, I/O errors, interruptions).

Why these choices
- `ReentrantLock` + `Condition` gives explicit control over wait/notify mechanics and avoids pitfalls of `wait()`/`notify()` on monitor objects.
- ExecutorService centralizes thread management and makes shutdown semantics reliable.


Go Implementation

Concurrency techniques used
- Goroutines: Workers run as goroutines. The program launches N worker goroutines and a writer goroutine.
- Channels as queues: A buffered `tasksCh` channel carries `*Task` pointers to workers; `resultsCh` carries processed result strings to the writer goroutine. Channels provide built-in synchronization and safe handoff of tasks.
- Synchronization primitives: A `sync.WaitGroup` waits for all workers to finish. A buffered `resultsCh` sized to the number of tasks reduces contention between workers and the writer.
- Safe shutdown: After submitting all tasks the main goroutine closes `tasksCh`. Workers range over the channel and exit when it is closed. After workers finish, main closes `resultsCh` to signal the writer to stop.

Error and resource handling
- Error returns: File operations return `error` values which are checked and logged with the `log` package. The writer goroutine uses `defer f.Close()` to ensure the file is closed even if a write fails.
- No exceptions: Go idiomatically uses explicit error returns rather than exceptions; the code handles errors inline and logs them without panic.
- Logging: `log.Printf` is used to record worker lifecycle events and any I/O errors.

Why these choices
- Channels and goroutines follow Go’s CSP-inspired model (communicating sequential processes), encouraging message passing over shared mutable state.
- `defer` simplifies resource cleanup and reduces the risk of leaks.


Comparison: Java vs Go Concurrency Models

- Threads vs goroutines: Java uses OS-backed JVM threads managed via ExecutorService; Go uses lightweight goroutines multiplexed onto OS threads by the runtime. Goroutines are cheaper to create and schedule.
- Shared-memory + locks vs message passing: Java implementation uses explicit locks and conditions to synchronize access to shared data structures. Go uses channels as the primary synchronization and communication primitive, reducing explicit locking.
- Exception handling: Java has exceptions (checked and unchecked). The code relies on try-catch to handle `IOException` and `InterruptedException`. Go uses explicit error returns; `defer` is used for resource cleanup. Go’s approach results in more visible error handling at the call site.
- Deadlock avoidance: In Java, careful ordering (lock usage) and using `Condition.signalAll()` avoid missed signals and deadlocks; ExecutorService shutdown pattern prevents orphan threads. In Go, closing channels and using `range` loops provide deterministic termination without explicit lock ordering. Buffered channels and WaitGroups prevent goroutines from blocking indefinitely.
- Observability and tooling: Java’s mature logging frameworks and thread debugging tools help diagnose concurrency issues. Go’s runtime provides goroutine dumps and race detector (`-race`) to find data races.


Best practices illustrated

- Prefer higher-level concurrency abstractions (ExecutorService in Java; channels and goroutines in Go) over low-level thread creation.
- Always handle interruption and resource cleanup: catch `InterruptedException` in Java and use `Thread.currentThread().interrupt()`; use `defer` in Go to ensure resources are closed.
- Use locking carefully: protect shared writable resources (file writer) with a lock or serialize access through a dedicated writer goroutine.
- Signal termination explicitly: provide a clear protocol (close channel or queue close) so workers can exit gracefully.


Conclusion

Both implementations meet the assignment requirements but use different idioms. Java relies on explicit locks and thread pools to coordinate shared mutable state and uses exceptions for error propagation. Go uses channels and goroutines to favor message passing and explicit error returns plus `defer` for cleanup. Each approach has trade-offs: Java’s model gives explicit control and strong library support; Go’s model simplifies concurrency patterns and reduces the overhead of many concurrent workers.


References

Oracle. (n.d.). Java Platform, Standard Edition documentation. https://docs.oracle.com/javase/ 

The Go Authors. (n.d.). Go blog: Concurrency is not parallelism (and Go concurrency docs). https://blog.golang.org/

Go Team. (n.d.). Effective Go. https://golang.org/doc/effective_go.html

American Psychological Association. (2020). Publication manual of the American Psychological Association (7th ed.).

Note: Replace bracketed title/author/institution fields with your details before submission. This report follows APA 7 sections and references; for a formal submission convert to Word/PDF and ensure title-page formatting meets your instructor's specific requirements.
