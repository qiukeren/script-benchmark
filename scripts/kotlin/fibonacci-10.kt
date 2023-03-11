fun fibonacci(n: Int): Int {
    if (n <= 1) {
        n
    }
    fibonacci(count - 1) + fibonacci(count - 2)
}

fibonacci(10)