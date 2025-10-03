package slidingqueue

import org.scalatest.funsuite.AnyFunSuite
import scala.collection.immutable.Queue

class SlidingQueueTest extends AnyFunSuite {

  test("SlidingQueue maintains capacity") {
    val input = Iterator(1, 2, 3, 4, 5)
    val queues = SlidingQueue(input, 3).toSeq
    
    assert(queues.head == Queue(1))
    assert(queues(1) == Queue(1, 2))
    assert(queues(2) == Queue(1, 2, 3))
    assert(queues(3) == Queue(2, 3, 4))
    assert(queues(4) == Queue(3, 4, 5))
  }

  test("SlidingQueue with capacity 1") {
    val input = Iterator("a", "b", "c")
    val queues = SlidingQueue(input, 1).toSeq
    
    assert(queues.length == 3)
    assert(queues(0) == Queue("a"))
    assert(queues(1) == Queue("b"))
    assert(queues(2) == Queue("c"))
  }

  test("SlidingQueue with Seq implementation") {
    val input = Iterator(10, 20, 30, 40)
    val queues = SlidingQueue.withSeq(input, 2).toSeq
    
    assert(queues(0) == Seq(10))
    assert(queues(1) == Seq(10, 20))
    assert(queues(2) == Seq(20, 30))
    assert(queues(3) == Seq(30, 40))
  }

  test("longestWordLength finds max length in each queue") {
    val words = Iterator("hi", "hello", "hey")
    val queues = SlidingQueue.withSeq(words, 2)
    val maxLengths = SlidingQueue.longestWordLength(queues).toSeq
    
    assert(maxLengths(0) == 2)  // "hi"
    assert(maxLengths(1) == 5)  // "hi", "hello"
    assert(maxLengths(2) == 5)  // "hello", "hey"
  }

  test("wordFrequencies counts words correctly") {
    val words = Iterator("cat", "dog", "cat")
    val queues = SlidingQueue.withSeq(words, 3)
    val freqs = SlidingQueue.wordFrequencies(queues).toSeq
    
    assert(freqs(0) == Map("cat" -> 1))
    assert(freqs(1) == Map("cat" -> 1, "dog" -> 1))
    assert(freqs(2) == Map("cat" -> 2, "dog" -> 1))
  }

  test("cumulativeWordFrequencies accumulates correctly") {
    val words = Iterator("a", "b", "a")
    val queues = SlidingQueue.withSeq(words, 2)
    val cumFreqs = SlidingQueue.cumulativeWordFrequencies(queues).toSeq
    
    // Queue 1: ["a"] → cumulative: {a: 1}
    assert(cumFreqs(0) == Map("a" -> 1))
    // Queue 2: ["a", "b"] → adds a and b from queue → cumulative: {a: 2, b: 1}
    assert(cumFreqs(1) == Map("a" -> 2, "b" -> 1))
    // Queue 3: ["b", "a"] → adds b and a from queue → cumulative: {a: 3, b: 2}
    assert(cumFreqs(2) == Map("a" -> 3, "b" -> 2))
  }

  test("empty iterator produces no queues") {
    val input = Iterator.empty[Int]
    val queues = SlidingQueue(input, 3).toSeq
    assert(queues.isEmpty)
  }

  test("capacity must be positive") {
    assertThrows[IllegalArgumentException] {
      SlidingQueue(Iterator(1, 2, 3), 0)
    }
  }
}
