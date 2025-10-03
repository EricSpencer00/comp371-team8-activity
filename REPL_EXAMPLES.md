# Scala REPL Examples for Team Activity

## Starting the REPL

```bash
cd /Users/ericspencer/GitHub/comp371-team8-activity
sbt console
```

---

## Part 1: Basic Iterator Creation and Exploration

```scala
// Create iterators from scratch
val iter1 = Iterator(1, 2, 3, 4, 5)
val iter2 = Iterator("apple", "banana", "cherry")
val iter3 = Iterator.range(1, 10)

// What does an iterator look like?
println(iter1)  // non-empty iterator

// Convert to Seq (consumes the iterator)
val seq1 = iter1.toSeq
println(seq1)  // Vector(1, 2, 3, 4, 5)

// Try to use iter1 again - what happens?
println(iter1.toSeq)  // Vector() - it's empty!

// For comprehension
val iter4 = Iterator.range(1, 6)
for (x <- iter4) println(s"Value: $x")
```

---

## Part 2: map, foldLeft, and scanLeft

```scala
// MAP - transform each element
val nums1 = Iterator(1, 2, 3, 4, 5)
val doubled = nums1.map(_ * 2)
println(doubled.toSeq)  // Vector(2, 4, 6, 8, 10)

// FOLDLEFT - accumulate to single value
val nums2 = Iterator(1, 2, 3, 4, 5)
val sum = nums2.foldLeft(0)(_ + _)
println(sum)  // 15

// SCANLEFT - show intermediate accumulation
val nums3 = Iterator(1, 2, 3, 4, 5)
val runningSum = nums3.scanLeft(0)(_ + _)
println(runningSum.toSeq)  // Vector(0, 1, 3, 6, 10, 15)

// Another scanLeft example
val words = Iterator("a", "b", "c", "d")
val accumulated = words.scanLeft("")(_ + _)
println(accumulated.toSeq)  // Vector("", "a", "ab", "abc", "abcd")
```

---

## Part 3: Sliding Queue from Scratch

```scala
// Define the sliding queue function
def slidingQueue[A](iter: Iterator[A], capacity: Int): Iterator[Seq[A]] = {
  iter.scanLeft(Seq.empty[A]) { (queue, element) =>
    val newQueue = queue :+ element
    if (newQueue.length > capacity) newQueue.drop(1) else newQueue
  }.drop(1)
}

// Test with strings
val words = Iterator("one", "two", "three", "four", "five", "six")
val queues = slidingQueue(words, 3)
queues.foreach(q => println(s"Queue: $q"))

// Expected output:
// Queue: Vector(one)
// Queue: Vector(one, two)
// Queue: Vector(one, two, three)
// Queue: Vector(two, three, four)
// Queue: Vector(three, four, five)
// Queue: Vector(four, five, six)
```

---

## Part 4: Transform Queues to Statistics

```scala
// Longest word length in each queue
def longestWordLength(wordQueues: Iterator[Seq[String]]): Iterator[Int] = {
  wordQueues.map { queue =>
    if (queue.isEmpty) 0
    else queue.map(_.length).max
  }
}

val words2 = Iterator("hi", "hello", "hey", "greetings", "yo", "salutations")
val queues2 = slidingQueue(words2, 3)
val maxLengths = longestWordLength(queues2)
maxLengths.foreach(len => println(s"Max length: $len"))

// Combined view
val words3 = Iterator("cat", "elephant", "dog", "hippopotamus")
val queues3 = slidingQueue(words3, 3).map { queue =>
  val maxLen = if (queue.isEmpty) 0 else queue.map(_.length).max
  (queue, maxLen)
}
queues3.foreach { case (queue, maxLen) =>
  println(s"Queue: $queue => Max length: $maxLen")
}
```

---

## Part 5: Word Frequency Analysis (for Word Clouds)

```scala
// Word frequencies in each queue
def wordFrequencies(wordQueues: Iterator[Seq[String]]): Iterator[Map[String, Int]] = {
  wordQueues.map { queue =>
    queue.groupBy(identity).view.mapValues(_.size).toMap
  }
}

val text = Iterator("the", "cat", "and", "the", "dog", "and", "the", "bird")
val textQueues = slidingQueue(text, 4)
val frequencies = wordFrequencies(textQueues)
frequencies.foreach(f => println(s"Frequencies: $f"))

// Cumulative frequencies (more efficient for word clouds)
def cumulativeWordFrequencies(wordQueues: Iterator[Seq[String]]): Iterator[Map[String, Int]] = {
  wordQueues.scanLeft(Map.empty[String, Int]) { (cumulative, queue) =>
    queue.foldLeft(cumulative) { (acc, word) =>
      acc.updated(word, acc.getOrElse(word, 0) + 1)
    }
  }.drop(1)
}

val text2 = Iterator("a", "b", "a", "c", "b", "a", "d")
val textQueues2 = slidingQueue(text2, 3)
val cumFreqs = cumulativeWordFrequencies(textQueues2)
cumFreqs.foreach(f => println(s"Cumulative: $f"))
```

---

## Part 6: Using the Project Code

```scala
// Import the project code
import slidingqueue.SlidingQueue
import scala.collection.immutable.Queue

// Basic sliding queue with Queue type
val numbers = Iterator(1, 2, 3, 4, 5, 6)
val numQueues = SlidingQueue(numbers, 3)
numQueues.foreach(q => println(q))

// With Seq type
val words4 = Iterator("alpha", "beta", "gamma", "delta")
val wordQueues = SlidingQueue.withSeq(words4, 2)
wordQueues.foreach(q => println(q))

// Longest word length
val words5 = Iterator("hi", "hello", "hey", "greetings")
val queues5 = SlidingQueue.withSeq(words5, 3)
val maxLengths2 = SlidingQueue.longestWordLength(queues5)
maxLengths2.foreach(println)

// Word frequencies
val words6 = Iterator("cat", "dog", "cat", "bird", "dog", "cat")
val queues6 = SlidingQueue.withSeq(words6, 3)
val freqs2 = SlidingQueue.wordFrequencies(queues6)
freqs2.foreach(println)
```

---

## Part 7: Exploring groupBy (from processtree)

```scala
// Simple groupBy example
val data = List(("Alice", 25), ("Bob", 30), ("Alice", 35), ("Charlie", 30))
val grouped = data.groupBy(_._2)  // Group by age
println(grouped)
// Map(30 -> List((Bob,30), (Charlie,30)), 25 -> List((Alice,25)), 35 -> List((Alice,35)))

// Transform to more useful format
val ageToNames = data.groupBy(_._2).view.mapValues(_.map(_._1)).toMap
println(ageToNames)
// Map(30 -> List(Bob, Charlie), 25 -> List(Alice), 35 -> List(Alice))

// Word frequency using groupBy
val words7 = List("cat", "dog", "cat", "bird", "dog", "cat")
val wordCounts = words7.groupBy(identity).view.mapValues(_.size).toMap
println(wordCounts)
// Map(cat -> 3, dog -> 2, bird -> 1)
```

---

## Part 8: Performance and Laziness

```scala
// Iterators are lazy - no computation until needed
val lazyIter = Iterator.range(1, 1000000).map { x =>
  println(s"Computing $x")
  x * 2
}
println("Iterator created, but nothing computed yet!")

// Now take first 3 elements - only those are computed
lazyIter.take(3).foreach(println)

// Compare with eager evaluation
val eagerList = (1 to 100).toList.map { x =>
  println(s"Computing $x")
  x * 2
}
// All 100 elements computed immediately!
```

---

## Tips for REPL Usage

1. **Reload after code changes:**
   ```scala
   :quit
   // Then restart: sbt console
   ```

2. **Import project classes:**
   ```scala
   import slidingqueue._
   ```

3. **Check type of expression:**
   ```scala
   :type Iterator(1,2,3).map(_ * 2)
   ```

4. **Paste mode for multi-line code:**
   ```scala
   :paste
   // Enter your code
   // Press Ctrl+D when done
   ```

5. **Show available methods:**
   ```scala
   Iterator(1,2,3).  // Press Tab to see methods
   ```

---

## Comparing to Imperative Version

```scala
// IMPERATIVE (mutable, hard to test)
var queue = scala.collection.mutable.Queue[String]()
val capacity = 3
val words = List("one", "two", "three", "four", "five")

for (word <- words) {
  queue.enqueue(word)
  if (queue.size > capacity) queue.dequeue()
  println(s"Queue: $queue")
}

// FUNCTIONAL (immutable, easy to test)
def slidingQueueFunc[A](iter: Iterator[A], cap: Int): Iterator[Seq[A]] = {
  iter.scanLeft(Seq.empty[A]) { (q, elem) =>
    val newQ = q :+ elem
    if (newQ.length > cap) newQ.drop(1) else newQ
  }.drop(1)
}

val wordsIter = Iterator("one", "two", "three", "four", "five")
slidingQueueFunc(wordsIter, 3).foreach(q => println(s"Queue: $q"))
```

Both produce the same output, but the functional version is:
- Immutable
- Testable without side effects
- Composable with other operations
- Easier to reason about
