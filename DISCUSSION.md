# COMP 371 - Team 8 Activity: Immutable Sliding Queue Discussion Guide

**Team Members:** [Add your names here]

**Date:** October 3, 2025

---

## Overview

This document contains our team's exploration of immutable iterators and sliding queues in Scala, along with our discussion and findings.

---

## Discussion Questions and Answers

### 1. What did you notice about the processtree version based on groupBy?

**Our observations:**

- The `groupBy` approach in processtree-scala demonstrates functional edge reversal
- It transforms a flat sequence of child-to-parent edges into a map where each parent maps to a sequence of children
- Key advantages:
  - Immutable data structures
  - Declarative and concise
  - Better separation of concerns compared to imperative version
  - More testable

**Example code from exploration:**
```scala
// Simplified example of groupBy pattern
val childToParent = List((2, 1), (3, 1), (4, 2), (5, 2))
val parentToChildren = childToParent.groupBy(_._2).view.mapValues(_.map(_._1)).toMap
// Result: Map(1 -> List(2, 3), 2 -> List(4, 5))
```

---

### 2. What does an iterator's string representation look like? And what happens to the iterator after you apply toSeq to it?

**Our findings:**

- **String representation:** An iterator's string representation is non-descriptive, typically showing something like `non-empty iterator` or `empty iterator`
- **After toSeq:** The iterator becomes exhausted (empty) after calling `toSeq`
- **Key insight:** Iterators are single-use, stateful objects - they can only be traversed once

**Example demonstration:**
```scala
val iter = Iterator(1, 2, 3)
println(iter)  // Shows: non-empty iterator
val seq = iter.toSeq
println(seq)   // Shows: List(1, 2, 3)
println(iter.toSeq)  // Shows: List() - iterator is now empty!
```

---

### 3. How would you compare map, foldLeft, and scanLeft? What are their similarities and differences?

**Our comparison:**

| Method | Input | Output | Purpose | Example |
|--------|-------|--------|---------|---------|
| `map` | Iterator[A] | Iterator[B] | Transform each element independently | `Iterator(1,2,3).map(_ * 2)` → `Iterator(2,4,6)` |
| `foldLeft` | Iterator[A] | B | Accumulate to single value | `Iterator(1,2,3).foldLeft(0)(_ + _)` → `6` |
| `scanLeft` | Iterator[A] | Iterator[B] | Show intermediate accumulation steps | `Iterator(1,2,3).scanLeft(0)(_ + _)` → `Iterator(0,1,3,6)` |

**Key differences:**
- `map`: Stateless transformation, 1-to-1 mapping
- `foldLeft`: Stateful accumulation, many-to-1 reduction
- `scanLeft`: Stateful accumulation, many-to-many (keeps history)

**Why scanLeft is perfect for sliding queues:**
- Maintains state across iterations
- Produces intermediate results
- Allows functional implementation of windowing operations

---

### 4. How would you compare your immutable, iterator-based implementation of the sliding queue to the original ("non-testable") imperative one in terms of maintainability/separation of concerns and testability?

**Our analysis:**

| Aspect | Imperative Version | Immutable Iterator Version |
|--------|-------------------|---------------------------|
| **Mutability** | Uses mutable state (variables, collections) | Pure immutable data structures |
| **Separation of Concerns** | I/O and logic mixed together | Clear separation: iterator produces data, logic processes it |
| **Testability** | Hard to test without actual I/O | Easy to test with mock iterators |
| **Maintainability** | State changes make reasoning difficult | Predictable, easier to understand |
| **Composability** | Limited reusability | High composability through chaining |

**Example of improved testability:**
```scala
// Easy to test with mock data
val testInput = Iterator("word1", "word2", "word3")
val queues = SlidingQueue.withSeq(testInput, 2)
// No I/O needed, pure function testing
```

---

### 5. How does the last bullet item above relate to project 2b? Which method can you use to generate the word clouds from the queues? And which method should you use to do this efficiently?

**Our thoughts:**

**Relation to Project 2b:**
- Word clouds need to track word frequencies over streaming data
- Sliding queues allow processing windows of text
- Perfect for analyzing trends in text streams

**Methods for generating word clouds:**

1. **For individual windows:** Use `wordFrequencies`
   ```scala
   def wordFrequencies(wordQueues: Iterator[Seq[String]]): Iterator[Map[String, Int]] = {
     wordQueues.map { queue =>
       queue.groupBy(identity).view.mapValues(_.size).toMap
     }
   }
   ```

2. **For cumulative tracking (more efficient):** Use `cumulativeWordFrequencies` with `scanLeft`
   ```scala
   def cumulativeWordFrequencies(wordQueues: Iterator[Seq[String]]): Iterator[Map[String, Int]] = {
     wordQueues.scanLeft(Map.empty[String, Int]) { (cumulative, queue) =>
       queue.foldLeft(cumulative) { (acc, word) =>
         acc.updated(word, acc.getOrElse(word, 0) + 1)
       }
     }.drop(1)
   }
   ```

**Efficiency consideration:**
- `scanLeft` is more efficient for cumulative statistics
- Avoids recomputing frequencies from scratch for each window
- Single pass through data with O(1) updates per word

---

### 6. How do the last few questions of quiz 1, part 1, relate to this project?

**Our understanding:**

[Add your discussion here about how quiz 1 questions relate to:]
- Iterator behavior and state
- Functional programming concepts
- Immutability vs. mutability
- Higher-order functions (map, fold, scan)
- Lazy evaluation
- Time/space complexity considerations

---

### 7. What else did you find noteworthy or worth wondering about?

**Additional observations:**

1. **Lazy evaluation:**
   - Iterators don't compute values until needed
   - Memory efficient for large data streams
   - Trade-off: can't traverse multiple times

2. **Type safety:**
   - Scala's type system catches errors at compile time
   - Generic implementation works for any type

3. **Performance considerations:**
   - Queue operations (enqueue/dequeue) are O(1) amortized
   - Important for real-time processing

4. **Alternative implementations:**
   - Could use `sliding` method: `iterator.sliding(capacity)`
   - Our `scanLeft` approach is more educational and flexible

5. **Real-world applications:**
   - Stream processing systems (Spark, Flink)
   - Time-series analysis
   - Real-time analytics
   - Network packet analysis

---

## Code Snippets

### Basic Iterator Exploration

```scala
// Creating iterators
val iter1 = Iterator(1, 2, 3, 4, 5)
val iter2 = Iterator.range(1, 10)

// Iterator is consumed after use
val seq = iter1.toSeq  // List(1, 2, 3, 4, 5)
println(iter1.toSeq)   // List() - empty!
```

### Sliding Queue Implementation

```scala
def slidingQueue[A](iter: Iterator[A], capacity: Int): Iterator[Seq[A]] = {
  iter.scanLeft(Seq.empty[A]) { (queue, element) =>
    val newQueue = queue :+ element
    if (newQueue.length > capacity) newQueue.drop(1) 
    else newQueue
  }.drop(1)
}

// Usage
val words = Iterator("one", "two", "three", "four", "five")
val queues = slidingQueue(words, 3)
queues.foreach(println)
// Output:
// List(one)
// List(one, two)
// List(one, two, three)
// List(two, three, four)
// List(three, four, five)
```

### Finding Longest Word in Each Queue

```scala
def longestWordLength(wordQueues: Iterator[Seq[String]]): Iterator[Int] = {
  wordQueues.map { queue =>
    if (queue.isEmpty) 0
    else queue.map(_.length).max
  }
}

val words = Iterator("hi", "hello", "hey", "greetings")
val queues = slidingQueue(words, 3)
val maxLengths = longestWordLength(queues)
maxLengths.foreach(len => println(s"Max length: $len"))
```

### Word Frequency Analysis

```scala
def wordFrequencies(wordQueues: Iterator[Seq[String]]): Iterator[Map[String, Int]] = {
  wordQueues.map { queue =>
    queue.groupBy(identity).view.mapValues(_.size).toMap
  }
}

val text = Iterator("the", "cat", "and", "the", "dog")
val textQueues = slidingQueue(text, 3)
val frequencies = wordFrequencies(textQueues)
frequencies.foreach(println)
```

---

## Running the Code

### Using the Scala REPL

```bash
cd /Users/ericspencer/GitHub/comp371-team8-activity
sbt console
```

Then paste code snippets to explore.

### Running the main application

```bash
sbt run
```

### Running tests

```bash
sbt test
```

### Using the worksheet

Open `src/main/scala/SlidingQueueActivity.worksheet.sc` in IntelliJ IDEA or VS Code with Metals extension.

---

## References

1. [Iterators Scala Examples](https://github.com/lucproglangcourse/iterators-scala)
2. [Process Tree Scala (groupBy)](https://github.com/lucproglangcourse/processtree-scala)
3. [Scala Collections - reduce, fold, scan](https://alvinalexander.com/scala/how-to-walk-scala-collections-reduceleft-foldright-cookbook)
4. Course Notes (relevant section)

---

## Group Participation

**Team Members who participated in this discussion:**
- [Name 1]
- [Name 2]
- [Name 3]
- [Name 4]

**Date of discussion:** October 3, 2025

---

## Submission

This document is shared with:
- TA: [TA email]
- Instructor: [Instructor email]

**Sakai submission:** [URL of this shared document]
