package main

import (
	"flag"
	"fmt"
	"log"
	"math/rand"
	"os"
	"sync"
	"time"
)

func main() {
	var numWorkers int
	var numTasks int
	flag.IntVar(&numWorkers, "workers", 4, "number of worker goroutines")
	flag.IntVar(&numTasks, "tasks", 20, "number of tasks to process")
	flag.Parse()

	rand.Seed(time.Now().UnixNano())

	log.Printf("Starting: workers=%d tasks=%d", numWorkers, numTasks)

	tasksCh := make(chan *Task, numTasks)
	resultsCh := make(chan string, numTasks)

	var wg sync.WaitGroup
	wg.Add(numWorkers)
	for i := 1; i <= numWorkers; i++ {
		go worker(i, tasksCh, resultsCh, &wg)
	}

	var writerWg sync.WaitGroup
	writerWg.Add(1)
	results := make([]string, 0, numTasks)
	var resultsMu sync.Mutex
	go func() {
		defer writerWg.Done()
		f, err := os.Create("results_go.txt")
		if err != nil {
			log.Printf("error creating results_go.txt: %v", err)
			return
		}
		defer func() {
			if err := f.Close(); err != nil {
				log.Printf("error closing results file: %v", err)
			}
		}()

		for r := range resultsCh {
			if _, err := f.WriteString(r + "\n"); err != nil {
				log.Printf("error writing result: %v", err)
			}
			resultsMu.Lock()
			results = append(results, r)
			resultsMu.Unlock()
		}
	}()

	for i := 1; i <= numTasks; i++ {
		tasksCh <- &Task{ID: i, Payload: fmt.Sprintf("RideRequest-%d", i)}
	}
	close(tasksCh)

	wg.Wait()
	close(resultsCh)
	writerWg.Wait()

	resultsMu.Lock()
	count := len(results)
	resultsMu.Unlock()

	log.Printf("All workers finished. Results count: %d", count)
	for _, r := range results {
		fmt.Println(r)
	}
}
