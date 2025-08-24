package main

import (
	"fmt"
	"math/rand"
	"time"
)

type Task struct {
	ID      int
	Payload string
}

// Process simulates computational work by sleeping for a random time.
func (t *Task) Process() (int, string) {
	workMs := rand.Intn(401) + 100 // 100-500ms
	dur := time.Duration(workMs) * time.Millisecond
	time.Sleep(dur)
	msg := fmt.Sprintf("payload=%s (work %dms)", t.Payload, workMs)
	return workMs, msg
}
