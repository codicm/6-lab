Multi-threaded Ride Sharing Data Processor

This small Java project demonstrates a multithreaded data processing system with:
- A custom thread-safe `SharedTaskQueue` implemented with `ReentrantLock` and `Condition`.
- Multiple `Worker` threads that retrieve tasks, simulate work, and write results to a shared list and `results.txt`.
- Proper synchronization to avoid race conditions and safe shutdown.
- Logging of thread lifecycle and errors.

Build & Run (PowerShell)

```powershell
cd "c:\Users\Chucky\projects\2025\learning projects\Assignment 6"
javac -d out src\\assignment6\\*.java
java -cp out assignment6.Main 4 20
```

The program accepts optional arguments: number of workers and number of tasks. It writes detailed results to `results.txt` in the project folder.
