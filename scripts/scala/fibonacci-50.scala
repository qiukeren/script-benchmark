def fibonacci(n: Long): Long = n match {
  case 0 | 1 => n
  case _ => fibonacci(n - 1) + fibonacci(n - 2)
}

fibonacci(50)