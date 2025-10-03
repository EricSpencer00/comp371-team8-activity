# COMP 371 - Team 8 Activity: Immutable Sliding Queue

## Overview

This project explores immutable iterators and sliding queues in Scala as part of a group activity. We implement a functional version of a sliding queue using iterators and study functional programming concepts like `map`, `foldLeft`, and `scanLeft`.

## Project Structure

```
comp371-team8-activity/
├── README.md                          # This file
├── DISCUSSION.md                       # Discussion questions and answers
├── build.sbt                          # SBT build configuration
├── project/
│   └── build.properties               # SBT version
├── src/
│   ├── main/
│   │   └── scala/
│   │       ├── SlidingQueueActivity.worksheet.sc  # Interactive worksheet
│   │       └── slidingqueue/
│   │           └── SlidingQueue.scala             # Main implementation
│   └── test/
│       └── scala/
│           └── slidingqueue/
│               └── SlidingQueueTest.scala         # Unit tests
├── iterators-scala/                   # Reference examples (cloned)
└── processtree-scala/                 # Reference examples (cloned)
```

## Prerequisites

- Java Development Kit (JDK) 11 or newer
- SBT (Scala Build Tool)
- Optional: IntelliJ IDEA with Scala plugin or VS Code with Metals extension

### Installing Prerequisites on macOS

```bash
# Install Java via Homebrew
brew install openjdk@17

# Install SBT via Homebrew
brew install sbt

# Optional: Install Metals for VS Code
# Install the "Scala (Metals)" extension in VS Code
```

## Getting Started

### 1. Clone and Setup (Already Done)

The project is already set up with:
- ✅ Cloned reference repositories (`iterators-scala`, `processtree-scala`)
- ✅ Created SBT build configuration
- ✅ Created main implementation and tests
- ✅ Created interactive worksheet
- ✅ Created discussion guide

### 2. Run Tests

```bash
cd /Users/ericspencer/GitHub/comp371-team8-activity
sbt test
```

### 3. Run the Application

```bash
sbt run
```

### 4. Use the Scala REPL

```bash
sbt console
```

Then you can experiment:

```scala
import slidingqueue.SlidingQueue

// Create a sliding queue
val words = Iterator("one", "two", "three", "four", "five")
val queues = SlidingQueue.withSeq(words, 3)
queues.foreach(println)

// Find longest words
val words2 = Iterator("hi", "hello", "hey", "greetings")
val queues2 = SlidingQueue.withSeq(words2, 3)
val maxLengths = SlidingQueue.longestWordLength(queues2)
maxLengths.foreach(println)
```

### 5. Use the Interactive Worksheet

Open `src/main/scala/SlidingQueueActivity.worksheet.sc` in:
- **IntelliJ IDEA:** Right-click → "Evaluate Worksheet"
- **VS Code with Metals:** The worksheet will automatically evaluate

## Key Concepts Explored

### 1. Iterator Behavior
- Iterators are single-use, stateful objects
- String representation: `non-empty iterator` or `empty iterator`
- Consumed after `toSeq`, `foreach`, or other terminal operations

### 2. Functional Transformations

**map** - Transform each element independently:
```scala
Iterator(1, 2, 3).map(_ * 2)  // Iterator(2, 4, 6)
```

**foldLeft** - Accumulate to single value:
```scala
Iterator(1, 2, 3).foldLeft(0)(_ + _)  // 6
```

**scanLeft** - Show intermediate steps:
```scala
Iterator(1, 2, 3).scanLeft(0)(_ + _)  // Iterator(0, 1, 3, 6)
```

### 3. Sliding Queue Implementation

Using `scanLeft` to maintain a sliding window:

```scala
def slidingQueue[A](iter: Iterator[A], capacity: Int): Iterator[Seq[A]] = {
  iter.scanLeft(Seq.empty[A]) { (queue, element) =>
    val newQueue = queue :+ element
    if (newQueue.length > capacity) newQueue.drop(1) 
    else newQueue
  }.drop(1)
}
```

### 4. Applications

- **Word Cloud Generation:** Track word frequencies in sliding windows
- **Stream Processing:** Process unbounded data streams efficiently
- **Time-Series Analysis:** Analyze data in temporal windows

## Exploring Reference Projects

### iterators-scala

```bash
cd iterators-scala
sbt test
sbt run
```

Explore functional vs imperative implementations of stream processing.

### processtree-scala

```bash
cd processtree-scala
sbt test
```

Study the `groupBy` approach for functional data transformation.

## Discussion Questions

See `DISCUSSION.md` for detailed answers to:

1. What did you notice about the processtree version based on groupBy?
2. What does an iterator's string representation look like?
3. How would you compare map, foldLeft, and scanLeft?
4. How does this compare to imperative implementations?
5. How does this relate to project 2b and word clouds?
6. How do quiz 1 questions relate to this project?
7. What else did you find noteworthy?

## Team Members

- [Add your names here]

## References

- [Iterators Scala Examples](https://github.com/lucproglangcourse/iterators-scala)
- [Process Tree Scala (groupBy)](https://github.com/lucproglangcourse/processtree-scala)
- [Scala Collections Cookbook](https://alvinalexander.com/scala/how-to-walk-scala-collections-reduceleft-foldright-cookbook)
- Course Notes (relevant section)

## License

Educational project for COMP 371
