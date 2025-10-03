package slidingqueue

import scala.collection.immutable.Queue

/** Immutable sliding queue implementation using iterators */
object SlidingQueue {

  /**
   * Creates a sliding queue iterator from an input iterator
   * @param iter The input iterator
   * @param capacity The maximum capacity of the queue
   * @tparam A The type of elements
   * @return Iterator of queues, each representing a window of elements
   */
  def apply[A](iter: Iterator[A], capacity: Int): Iterator[Queue[A]] = {
    require(capacity > 0, "Capacity must be positive")
    
    iter.scanLeft(Queue.empty[A]) { (queue, element) =>
      val newQueue = queue.enqueue(element)
      if (newQueue.size > capacity) newQueue.dequeue._2 
      else newQueue
    }.drop(1) // Drop the initial empty queue
  }

  /**
   * Alternative implementation using Seq
   */
  def withSeq[A](iter: Iterator[A], capacity: Int): Iterator[Seq[A]] = {
    require(capacity > 0, "Capacity must be positive")
    
    iter.scanLeft(Seq.empty[A]) { (queue, element) =>
      val newQueue = queue :+ element
      if (newQueue.length > capacity) newQueue.drop(1) 
      else newQueue
    }.drop(1)
  }

  /**
   * Transform an iterator of queues to an iterator of statistics
   * Example: longest word length in each queue
   */
  def longestWordLength(wordQueues: Iterator[Seq[String]]): Iterator[Int] = {
    wordQueues.map { queue =>
      if (queue.isEmpty) 0
      else queue.map(_.length).max
    }
  }

  /**
   * Calculate word frequencies in each queue
   * Useful for word cloud generation
   */
  def wordFrequencies(wordQueues: Iterator[Seq[String]]): Iterator[Map[String, Int]] = {
    wordQueues.map { queue =>
      queue.groupBy(identity).view.mapValues(_.size).toMap
    }
  }

  /**
   * Generate cumulative word frequencies across all queues
   * This shows how to efficiently build word clouds from streaming data
   */
  def cumulativeWordFrequencies(wordQueues: Iterator[Seq[String]]): Iterator[Map[String, Int]] = {
    wordQueues.scanLeft(Map.empty[String, Int]) { (cumulative, queue) =>
      queue.foldLeft(cumulative) { (acc, word) =>
        acc.updated(word, acc.getOrElse(word, 0) + 1)
      }
    }.drop(1)
  }

  def main(args: Array[String]): Unit = {
    println("=== Immutable Sliding Queue Examples ===\n")

    // Example 1: Basic sliding queue
    println("Example 1: Basic Sliding Queue")
    val numbers = Iterator(1, 2, 3, 4, 5, 6, 7, 8)
    val numQueues = apply(numbers, 3)
    numQueues.foreach(q => println(s"  $q"))

    // Example 2: Sliding queue with words
    println("\nExample 2: Sliding Queue with Words")
    val words = Iterator("the", "quick", "brown", "fox", "jumps", "over")
    val wordQueues = withSeq(words, 4)
    wordQueues.foreach(q => println(s"  $q"))

    // Example 3: Longest word in each queue
    println("\nExample 3: Longest Word Length in Each Queue")
    val words2 = Iterator("hi", "hello", "hey", "greetings", "yo", "salutations")
    val queues = withSeq(words2, 3)
    val maxLengths = longestWordLength(queues)
    maxLengths.foreach(len => println(s"  Max length: $len"))

    // Example 4: Word frequencies
    println("\nExample 4: Word Frequencies in Each Queue")
    val words3 = Iterator("cat", "dog", "cat", "bird", "dog", "cat", "fish")
    val wordQueues2 = withSeq(words3, 4)
    val freqs = wordFrequencies(wordQueues2)
    freqs.foreach(f => println(s"  $f"))

    // Example 5: Cumulative word frequencies
    println("\nExample 5: Cumulative Word Frequencies")
    val words4 = Iterator("a", "b", "a", "c", "b", "a")
    val wordQueues3 = withSeq(words4, 3)
    val cumFreqs = cumulativeWordFrequencies(wordQueues3)
    cumFreqs.foreach(f => println(s"  $f"))
  }
}
