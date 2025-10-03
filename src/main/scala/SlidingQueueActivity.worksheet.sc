// COMP 371 - Team 8 Activity: Immutable Sliding Queue with Iterators
// =====================================================================

// Part 1: Creating and Playing with Iterators
// --------------------------------------------

println("=== Part 1: Basic Iterator Creation ===\n")

// Create iterators from scratch using the factory method
val iter1 = Iterator(1, 2, 3, 4, 5)
val iter2 = Iterator("apple", "banana", "cherry")
val iter3 = Iterator.range(1, 10)

// Convert to sequences (note: this consumes the iterator!)
println("Converting iter1 to Seq:")
val seq1 = iter1.toSeq
println(s"Seq1: $seq1")

// Try using iter1 again - what happens?
println(s"iter1 after toSeq: ${iter1.toSeq}") // Will be empty!

// Using for comprehensions
println("\nUsing for comprehension with Iterator.range(1, 6):")
val iter4 = Iterator.range(1, 6)
for (x <- iter4) {
  println(s"Value: $x")
}


// Part 2: Transforming Iterators with map and scanLeft
// -----------------------------------------------------

println("\n\n=== Part 2: Transforming Iterators ===\n")

// Simple map example
val numbers = Iterator(1, 2, 3, 4, 5)
val doubled = numbers.map(_ * 2)
println(s"Doubled: ${doubled.toSeq}")

// Another map example with strings
val words = Iterator("hello", "world", "scala")
val lengths = words.map(_.length)
println(s"Word lengths: ${lengths.toSeq}")

// Using scanLeft - produces intermediate results
println("\nUsing scanLeft to show running totals:")
val nums = Iterator(1, 2, 3, 4, 5)
val runningSum = nums.scanLeft(0)(_ + _)
println(s"Running sum: ${runningSum.toSeq}")

// scanLeft with string concatenation
val wordIter = Iterator("a", "b", "c", "d")
val accumulated = wordIter.scanLeft("")(_ + _)
println(s"Accumulated strings: ${accumulated.toSeq}")


// Part 3: Implementing a Sliding Queue using scanLeft
// ---------------------------------------------------

println("\n\n=== Part 3: Sliding Queue Implementation ===\n")

// Function to create a sliding queue of a given capacity
def slidingQueue[A](iter: Iterator[A], capacity: Int): Iterator[Seq[A]] = {
  iter.scanLeft(Seq.empty[A]) { (queue, element) =>
    val newQueue = queue :+ element
    if (newQueue.length > capacity) newQueue.drop(1) else newQueue
  }.drop(1) // Drop the initial empty queue
}

// Test with strings
val stringIter = Iterator("one", "two", "three", "four", "five", "six", "seven")
val slidingQueues = slidingQueue(stringIter, 3)
println("Sliding queue (capacity 3) of strings:")
slidingQueues.foreach(q => println(s"  Queue: $q"))

// Another example with capacity 5
println("\nSliding queue (capacity 5) of numbers:")
val numberIter = Iterator(10, 20, 30, 40, 50, 60, 70, 80)
val slidingQueues2 = slidingQueue(numberIter, 5)
slidingQueues2.foreach(q => println(s"  Queue: $q"))


// Part 4: Transform Iterator of Queues to Iterator of Statistics
// --------------------------------------------------------------

println("\n\n=== Part 4: From Queues to Statistics ===\n")

// Find the length of the longest word in each queue
def longestWordLength(wordQueue: Iterator[Seq[String]]): Iterator[Int] = {
  wordQueue.map { queue =>
    if (queue.isEmpty) 0
    else queue.map(_.length).max
  }
}

val words2 = Iterator("hi", "hello", "hey", "greetings", "yo", "salutations", "sup")
val wordQueues = slidingQueue(words2, 3)
val maxLengths = longestWordLength(wordQueues)

println("Length of longest word in each queue (capacity 3):")
maxLengths.foreach(len => println(s"  Max length: $len"))

// Alternative: Show both the queue and the max length
println("\nQueues with their max word lengths:")
val words3 = Iterator("cat", "elephant", "dog", "hippopotamus", "ant", "rhinoceros")
val queuesWithStats = slidingQueue(words3, 4).map { queue =>
  val maxLen = if (queue.isEmpty) 0 else queue.map(_.length).max
  (queue, maxLen)
}
queuesWithStats.foreach { case (queue, maxLen) =>
  println(s"  Queue: $queue => Max length: $maxLen")
}


// Part 5: Comparison of map, foldLeft, and scanLeft
// -------------------------------------------------

println("\n\n=== Part 5: Comparing map, foldLeft, and scanLeft ===\n")

val data = Iterator(1, 2, 3, 4, 5)

// map: transforms each element independently
val mapped = data.map(_ * 2)
println(s"map (x => x * 2): ${mapped.toSeq}")

// foldLeft: accumulates to a single value
val data2 = Iterator(1, 2, 3, 4, 5)
val folded = data2.foldLeft(0)(_ + _)
println(s"foldLeft (sum): $folded")

// scanLeft: shows intermediate accumulation steps
val data3 = Iterator(1, 2, 3, 4, 5)
val scanned = data3.scanLeft(0)(_ + _)
println(s"scanLeft (running sum): ${scanned.toSeq}")


// Part 6: Advanced Example - Word Frequency in Sliding Windows
// ------------------------------------------------------------

println("\n\n=== Part 6: Advanced - Word Frequency in Windows ===\n")

// Count word frequencies in each sliding window
def wordFrequencies(wordQueue: Iterator[Seq[String]]): Iterator[Map[String, Int]] = {
  wordQueue.map { queue =>
    queue.groupBy(identity).view.mapValues(_.size).toMap
  }
}

val textStream = Iterator("the", "cat", "and", "the", "dog", "and", "the", "bird")
val textQueues = slidingQueue(textStream, 4)
val frequencies = wordFrequencies(textQueues)

println("Word frequencies in each sliding window (capacity 4):")
frequencies.foreach { freqMap =>
  println(s"  $freqMap")
}


println("\n\n=== Activity Complete! ===")
println("\nDiscussion Questions:")
println("1. What did you notice about the processtree version based on groupBy?")
println("2. What does an iterator's string representation look like?")
println("3. What happens to the iterator after you apply toSeq to it?")
println("4. How would you compare map, foldLeft, and scanLeft?")
println("5. How does this immutable implementation compare to imperative version?")
println("6. How does this relate to project 2b and word clouds?")
println("7. How do quiz 1 questions relate to this project?")
