package main

import (
	"fmt"
	"log"
	"sync"
)

func worker(id int, tasks <-chan *Task, resultsCh chan<- string, wg *sync.WaitGroup) {
	defer wg.Done()
	log.Printf("worker-%d started", id)
	for task := range tasks {
		if task == nil {
			continue
		}
		workMs, detail := task.Process()
		res := fmt.Sprintf("Task %d processed by worker-%d %s", task.ID, id, detail)
		_ = workMs
		resultsCh <- res
		log.Printf("worker-%d completed task %d", id, task.ID)
	}
	log.Printf("worker-%d exiting", id)
}
