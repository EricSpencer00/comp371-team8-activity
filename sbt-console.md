scala> // Create iterators
     | val iter = Iterator(1, 2, 3, 4, 5)
     | println(iter.toSeq) // Converts to Seq and consumes the iterator
     | 
     | // Lazy evaluation example
     | val lazyIter = Iterator.range(1, 10).map(x => x * 2)
     | println(lazyIter.take(3).toList) // Only computes the first 3 elements
List(1, 2, 3, 4, 5)
List(2, 4, 6)
val iter: Iterator[Int] = <iterator>
val lazyIter: Iterator[Int] = <iterator>
                                                                                                                                                 
scala> import slidingqueue.SlidingQueue
     | 
     | // Create a sliding queue
     | val words = Iterator("one", "two", "three", "four", "five")
     | val queues = SlidingQueue.withSeq(words, 3)
     | queues.foreach(println) // Prints sliding windows of size 3
List(one)
List(one, two)
List(one, two, three)
List(two, three, four)
List(three, four, five)
val words: Iterator[String] = <iterator>
val queues: Iterator[Seq[String]] = <iterator>
                                                                                                                                                 
scala> // Find the longest word in each queue
     | val words2 = Iterator("hi", "hello", "hey", "greetings")
     | val queues2 = SlidingQueue.withSeq(words2, 3)
     | val maxLengths = SlidingQueue.longestWordLength(queues2)
     | maxLengths.foreach(println) // Prints the length of the longest word in each queue
2
5
5
9
val words2: Iterator[String] = <iterator>
val queues2: Iterator[Seq[String]] = <iterator>
val maxLengths: Iterator[Int] = <iterator>
                                                                                                                                                 
scala> // Analyze word frequencies in sliding windows
     | val text = Iterator("the", "cat", "and", "the", "dog", "and", "the", "bird")
     | val textQueues = SlidingQueue.withSeq(text, 4)
     | val frequencies = SlidingQueue.wordFrequencies(textQueues)
     | frequencies.foreach(println) // Prints word frequencies for each window
Map(the -> 1)
Map(cat -> 1, the -> 1)
Map(cat -> 1, and -> 1, the -> 1)
Map(cat -> 1, and -> 1, the -> 2)
Map(dog -> 1, cat -> 1, and -> 1, the -> 1)
Map(dog -> 1, and -> 2, the -> 1)
Map(dog -> 1, and -> 1, the -> 2)
Map(bird -> 1, dog -> 1, and -> 1, the -> 1)
val text: Iterator[String] = <iterator>
val textQueues: Iterator[Seq[String]] = <iterator>
val frequencies: Iterator[Map[String, Int]] = <iterator>
                                                                                                                                                 
scala> // Track cumulative word frequencies
     | val text2 = Iterator("a", "b", "a", "c", "b", "a", "d")
     | val textQueues2 = SlidingQueue.withSeq(text2, 3)
     | val cumFreqs = SlidingQueue.cumulativeWordFrequencies(textQueues2)
     | cumFreqs.foreach(println) // Prints cumulative frequencies
Map(a -> 1)
Map(a -> 2, b -> 1)
Map(a -> 4, b -> 2)
Map(a -> 5, b -> 3, c -> 1)
Map(a -> 6, b -> 4, c -> 2)
Map(a -> 7, b -> 5, c -> 3)
Map(a -> 8, b -> 6, c -> 3, d -> 1)
val text2: Iterator[String] = <iterator>
val textQueues2: Iterator[Seq[String]] = <iterator>
val cumFreqs: Iterator[Map[String, Int]] = <iterator>
                                                                                                                                                 
scala> // map: Transform each element
     | val nums = Iterator(1, 2, 3, 4, 5).map(_ * 2)
     | println(nums.toSeq) // Prints: Vector(2, 4, 6, 8, 10)
     | 
     | // foldLeft: Accumulate to a single value
     | val sum = Iterator(1, 2, 3, 4, 5).foldLeft(0)(_ + _)
     | println(sum) // Prints: 15
     | 
     | // scanLeft: Show intermediate accumulation
     | val runningSum = Iterator(1, 2, 3, 4, 5).scanLeft(0)(_ + _)
     | println(runningSum.toSeq) // Prints: Vector(0, 1, 3, 6, 10, 15)
List(2, 4, 6, 8, 10)
15
List(0, 1, 3, 6, 10, 15)
val nums: Iterator[Int] = <iterator>
val sum: Int = 15
val runningSum: Iterator[Int] = <iterator>
                                                                                                                                                 
scala> // Group by example
     | val data = List(("Alice", 25), ("Bob", 30), ("Alice", 35), ("Charlie", 30))
     | val grouped = data.groupBy(_._2) // Group by age
     | println(grouped) // Prints: Map(30 -> List((Bob,30), (Charlie,30)), 25 -> List((Alice,25)), 35 -> List((Alice,35)))
HashMap(25 -> List((Alice,25)), 35 -> List((Alice,35)), 30 -> List((Bob,30), (Charlie,30)))
val data: List[(String, Int)] = List((Alice,25), (Bob,30), (Alice,35), (Charlie,30))
val grouped: Map[Int, List[(String, Int)]] = HashMap(25 -> List((Alice,25)), 35 -> List((Alice,35)), 30 -> List((Bob,30), (Charlie,30)))
                                                                                                                                                 
scala> // Demonstrate lazy evaluation
     | val lazyIter = Iterator.range(1, 1000000).map { x =>
     |   println(s"Computing $x")
     |   x * 2
     | }
     | println("Iterator created, but nothing computed yet!")
     | lazyIter.take(3).foreach(println) // Computes only the first 3 elements
Iterator created, but nothing computed yet!
Computing 1
2
Computing 2
4
Computing 3
6
val lazyIter: Iterator[Int] = <iterator>
                                                                                                                                                 
scala> // Test with your own data
     | val customData = Iterator("apple", "banana", "cherry", "date", "elderberry")
     | val customQueues = SlidingQueue.withSeq(customData, 2)
     | customQueues.foreach(println) // Prints sliding windows of size 2
List(apple)
List(apple, banana)
List(banana, cherry)
List(cherry, date)
List(date, elderberry)
val customData: Iterator[String] = <iterator>
val customQueues: Iterator[Seq[String]] = <iterator>
                                                                                                                                                 
scala> 