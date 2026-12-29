package com.example.data

object CurriculumRepository {

    val cpuDemoProgram: List<CpuInstruction> = listOf(
        CpuInstruction("0x00", "MOV", "R1, 6", "Load immediate value 6 into register R1"),
        CpuInstruction("0x04", "MOV", "R2, 4", "Load immediate value 4 into register R2"),
        CpuInstruction("0x08", "ADD", "R3, R1, R2", "ALU adds R1 + R2 and stores result in R3"),
        CpuInstruction("0x0C", "MUL", "R4, R3, 3", "ALU multiplies R3 × 3 and stores in R4"),
        CpuInstruction("0x10", "SUB", "R1, R4, R2", "ALU subtracts R4 - R2 and updates R1"),
        CpuInstruction("0x14", "STR", "[0x10], R4", "Write register R4 out to RAM address 0x10")
    )

    val topics: List<ComputerTopic> = listOf(
        ComputerTopic(
            id = "cpu_cycle",
            title = "How CPUs Execute Code",
            subtitle = "Fetch-decode-execute cycle, ALU, registers & pipelining",
            category = TrackCategory.HARDWARE,
            readTimeMinutes = 5,
            difficulty = "Core",
            summary = "Every line of Python, Kotlin, or C eventually becomes tiny binary instructions executed billions of times per second inside the processor's pipeline.",
            aiFollowUpPrompt = "Explain CPU pipelining hazards (data, control, structural) and how branch prediction keeps modern processors fast.",
            sections = listOf(
                LessonSection(
                    heading = "The Fetch–Decode–Execute Loop",
                    body = "A CPU is a relentless state machine driven by a clock signal. The Program Counter (PC) holds the memory address of the next instruction. Each cycle reads bytes from cache into the Instruction Register (IR), decodes the opcode, runs the operation inside the Arithmetic Logic Unit (ALU), and writes the result back to a register or RAM.",
                    diagram = """
                        [PC] ──▶ [Fetch from L1i Cache]
                                       │
                                       ▼
                        [Decode Opcode & Operands]
                                       │
                                       ▼
                        [ALU Execute / Address Calc]
                                       │
                                       ▼
                        [Write Back to Registers / RAM]
                    """.trimIndent(),
                    keyPoint = "Modern CPUs overlap these stages across 10–15+ pipeline steps so multiple instructions are in flight simultaneously."
                ),
                LessonSection(
                    heading = "From High-Level Code to Machine Ops",
                    body = "When you add two integers in Kotlin or C, the compiler translates that expression into register-to-register assembly instructions that move directly across silicon buses.",
                    codeLanguage = "asm",
                    codeExample = """
                        ; High-level: result = (a + b) * 2
                        MOV  R1, 6          ; a = 6
                        MOV  R2, 4          ; b = 4
                        ADD  R3, R1, R2     ; R3 = 10
                        SHL  R4, R3, 1      ; R4 = 20 (fast multiply by 2)
                    """.trimIndent(),
                    keyPoint = "Bit-shifting left by 1 (SHL) multiplies an integer by 2 in a single clock cycle."
                ),
                LessonSection(
                    heading = "Registers vs. Clock Speed",
                    body = "Clock speed (GHz) measures ticks per second, while Instructions Per Cycle (IPC) measures real work per tick. Modern cores gain speed from wide execution units, out-of-order execution, SIMD vector registers, and accurate branch prediction."
                )
            )
        ),
        ComputerTopic(
            id = "memory_hierarchy",
            title = "Memory & Storage Hierarchy",
            subtitle = "CPU cache, RAM, virtual memory & NVMe SSDs",
            category = TrackCategory.HARDWARE,
            readTimeMinutes = 6,
            difficulty = "Core",
            summary = "Computers balance speed, cost, and capacity using layered memory. Understanding cache locality is one of the fastest ways to speed up real software.",
            aiFollowUpPrompt = "Compare spatial locality vs temporal locality in CPU caches with a concrete C or Kotlin array traversal example.",
            sections = listOf(
                LessonSection(
                    heading = "Why Memory Is Layered",
                    body = "Fetching a byte from an L1 cache takes ~1 nanosecond. Fetching from RAM takes ~70–100 ns — nearly 100× slower. NVMe SSDs are thousands of times slower still, so operating systems and CPUs aggressively keep hot data close to the core.",
                    diagram = """
                        Registers   │  ~0.3 ns   │  Bytes
                        L1 Cache    │  ~1 ns     │  32–64 KB
                        L2 Cache    │  ~4 ns     │  256 KB–1 MB
                        L3 Cache    │  ~15 ns    │  8–64 MB
                        DRAM (RAM)  │  ~80 ns    │  8–128 GB
                        NVMe SSD    │  ~50 μs    │  256 GB–4 TB
                    """.trimIndent(),
                    keyPoint = "Sequential array loops run dramatically faster than linked-list pointer chasing because CPUs prefetch entire 64-byte cache lines."
                ),
                LessonSection(
                    heading = "Virtual Memory & Page Tables",
                    body = "Every process sees its own clean private address space starting near zero. The Memory Management Unit (MMU) and OS page tables translate virtual addresses into physical RAM frames, isolating apps from crashing one another."
                ),
                LessonSection(
                    heading = "Cache-Friendly Row Traversal",
                    body = "In row-major languages, iterating row by row reads contiguous memory lines instead of thrashing the cache.",
                    codeLanguage = "python",
                    codeExample = """
                        # Fast: contiguous row-major traversal
                        total = 0
                        for row in matrix:
                            for val in row:
                                total += val
                    """.trimIndent()
                )
            )
        ),
        ComputerTopic(
            id = "binary_logic",
            title = "Binary, Bits & Logic Gates",
            subtitle = "Transistors, Boolean algebra & two's complement",
            category = TrackCategory.HARDWARE,
            readTimeMinutes = 4,
            difficulty = "Beginner",
            summary = "Inside every microchip, billions of microscopic transistors switch voltage on or off. Grouped into logic gates, those switches perform arithmetic, text encoding, and graphics.",
            aiFollowUpPrompt = "Show me how two's complement represents negative integers and why hardware adders can subtract using addition.",
            sections = listOf(
                LessonSection(
                    heading = "Why Computers Use Base 2",
                    body = "Transistors reliably distinguish two voltage levels: LOW (0) and HIGH (1). This gives huge noise immunity compared to trying to measure 10 voltage levels accurately at 4 GHz."
                ),
                LessonSection(
                    heading = "Bitwise Operators in Code",
                    body = "Flag masks, permissions, networking subnets, and compression algorithms manipulate individual bits directly.",
                    codeLanguage = "kotlin",
                    codeExample = """
                        const val READ = 0b001
                        const val WRITE = 0b010
                        const val EXEC = 0b100

                        val perms = READ or WRITE        // 0b011 (3)
                        val canWrite = (perms and WRITE) != 0
                        val toggled = perms xor EXEC     // 0b111 (7)
                    """.trimIndent(),
                    keyPoint = "Try toggling live bits and gates inside MacNet's Systems tab."
                ),
                LessonSection(
                    heading = "Universal Gates: NAND & NOR",
                    body = "Every single digital circuit — from an adder to an entire CPU — can be constructed exclusively out of NAND gates."
                )
            )
        ),
        ComputerTopic(
            id = "os_kernels",
            title = "Operating Systems & Kernels",
            subtitle = "Processes, threads, scheduling & system calls",
            category = TrackCategory.SYSTEMS,
            readTimeMinutes = 6,
            difficulty = "Intermediate",
            summary = "The OS kernel acts as the referee between hardware and applications — multiplexing CPU cores, protecting memory, managing files, and handling interrupts.",
            aiFollowUpPrompt = "Explain the difference between a process, an OS thread, and a Kotlin coroutine, and when context switching becomes expensive.",
            sections = listOf(
                LessonSection(
                    heading = "User Mode vs. Kernel Mode",
                    body = "Normal apps run in restricted User Mode so a buggy app can't overwrite arbitrary hardware registers. To open a file or send a packet, code triggers a System Call (syscall) that safely traps into privileged Kernel Mode.",
                    diagram = """
                        [User App]  open("data.txt")
                            │  syscall trap
                            ▼
                        [OS Kernel] VFS ─▶ File System ─▶ NVMe Driver
                            │  return fd = 3
                            ▼
                        [User App]  reads using descriptor 3
                    """.trimIndent()
                ),
                LessonSection(
                    heading = "Processes vs. Threads",
                    body = "A process owns isolated virtual memory, file descriptors, and security context. Threads live inside a process and share the same heap memory while keeping separate stacks and CPU registers.",
                    keyPoint = "Shared memory makes threads fast to communicate — and vulnerable to race conditions without mutexes or immutability."
                )
            )
        ),
        ComputerTopic(
            id = "compilers_vms",
            title = "Compilers, Interpreters & VMs",
            subtitle = "Lexing, ASTs, bytecode, JIT & garbage collection",
            category = TrackCategory.PROGRAMMING,
            readTimeMinutes = 6,
            difficulty = "Intermediate",
            summary = "Learn how source text becomes running software — from token streams and Abstract Syntax Trees to LLVM machine code and JVM/V8 Just-In-Time optimization.",
            aiFollowUpPrompt = "Walk through lexing, parsing an AST, and generating bytecode for the expression 'let x = 2 + 3 * 4'.",
            sections = listOf(
                LessonSection(
                    heading = "The Compilation Pipeline",
                    body = "Both ahead-of-time (AOT) compilers and modern JIT runtimes share a front-end pipeline that checks syntax and types before lowering code into an intermediate representation (IR).",
                    diagram = """
                        Source Text ──▶ Lexer (Tokens)
                                            │
                                            ▼
                                      Parser (AST)
                                            │
                                            ▼
                                   Type Checker & IR
                                     /            \
                          Bytecode + VM        Native Binary
                          (Kotlin/JVM)         (C, Rust, Go)
                    """.trimIndent()
                ),
                LessonSection(
                    heading = "How Code Becomes Data (AST)",
                    body = "Expression precedence is preserved naturally in tree structures where deeper nodes evaluate first.",
                    codeLanguage = "python",
                    codeExample = """
                        # 2 + 3 * 4 parsed as an AST:
                        #     (+)
                        #    /   \
                        #   2    (*)
                        #       /   \
                        #      3     4
                        import ast
                        tree = ast.parse("2 + 3 * 4", mode="eval")
                        print(ast.dump(tree))
                    """.trimIndent()
                )
            )
        ),
        ComputerTopic(
            id = "networking_web",
            title = "Computer Networks & HTTP",
            subtitle = "Packets, TCP/IP, DNS lookup & TLS encryption",
            category = TrackCategory.NETWORKING,
            readTimeMinutes = 5,
            difficulty = "Core",
            summary = "Follow a single API request from your phone through DNS resolution, the TCP three-way handshake, TLS encryption, routers, and back.",
            aiFollowUpPrompt = "Compare TCP, UDP, and QUIC (HTTP/3) and explain why streaming video and games sometimes prefer UDP.",
            sections = listOf(
                LessonSection(
                    heading = "Life of an HTTPS Request",
                    body = "Before any JSON arrives, your device asks DNS for the server's IP address, negotiates a reliable TCP connection (SYN → SYN-ACK → ACK), establishes TLS session keys, and then sends the encrypted HTTP request.",
                    diagram = """
                        Client                       Server
                          │ ── DNS Query ──▶ (IP)
                          │ ── TCP SYN ─────────────▶ │
                          │ ◀─ TCP SYN-ACK ─────────  │
                          │ ── TCP ACK ─────────────▶ │
                          │ ◀─ TLS Handshake ───────▶ │
                          │ ── GET /api/data ───────▶ │
                          │ ◀─ 200 OK (JSON) ───────  │
                    """.trimIndent(),
                    keyPoint = "HTTP/3 replaces TCP with QUIC over UDP to eliminate head-of-line blocking and speed up mobile reconnects."
                )
            )
        ),
        ComputerTopic(
            id = "data_structures",
            title = "Data Structures & Big-O",
            subtitle = "Arrays, hash maps, trees, graphs & asymptotic cost",
            category = TrackCategory.ALGORITHMS,
            readTimeMinutes = 7,
            difficulty = "Core",
            summary = "Choosing the right data structure turns sluggish software into instant experiences. Learn how memory layout directly drives Big-O runtime.",
            aiFollowUpPrompt = "Explain how a HashMap handles collisions (chaining vs open addressing) and why resizing triggers amortized O(1) inserts.",
            sections = listOf(
                LessonSection(
                    heading = "Common Complexities at a Glance",
                    body = "Big-O describes how runtime or memory grows as input size (n) scales toward millions of items.",
                    diagram = """
                        O(1)       HashMap lookup, array index
                        O(log n)   Binary search, balanced BST
                        O(n)       Single loop scan
                        O(n log n) MergeSort, TimSort, QuickSort avg
                        O(n²)      Nested loops over all pairs
                    """.trimIndent()
                ),
                LessonSection(
                    heading = "Binary Search: Halving the Search Space",
                    body = "When data is sorted, each comparison eliminates half the remaining candidates. Searching 1,000,000 items takes at most 20 checks!",
                    codeLanguage = "kotlin",
                    codeExample = """
                        fun binarySearch(nums: IntArray, target: Int): Int {
                            var lo = 0
                            var hi = nums.lastIndex
                            while (lo <= hi) {
                                val mid = lo + (hi - lo) / 2
                                when {
                                    nums[mid] == target -> return mid
                                    nums[mid] < target -> lo = mid + 1
                                    else -> hi = mid - 1
                                }
                            }
                            return -1
                        }
                    """.trimIndent(),
                    keyPoint = "Using lo + (hi - lo) / 2 avoids integer overflow on huge arrays."
                )
            )
        ),
        ComputerTopic(
            id = "concurrency",
            title = "Concurrency & Parallelism",
            subtitle = "Multi-core CPUs, race conditions, deadlocks & async",
            category = TrackCategory.SYSTEMS,
            readTimeMinutes = 6,
            difficulty = "Advanced",
            summary = "Concurrency is structuring independent tasks cleanly; parallelism is executing them simultaneously across multiple CPU cores.",
            aiFollowUpPrompt = "Explain how async/await and coroutines handle thousands of I/O requests on only a handful of OS threads.",
            sections = listOf(
                LessonSection(
                    heading = "The Anatomy of a Race Condition",
                    body = "Even a simple line like counter++ is NOT atomic! It compiles into Read → Increment → Write. Two threads running simultaneously can both read 5 and write back 6, silently losing an update.",
                    codeLanguage = "rust",
                    codeExample = """
                        use std::sync::atomic::{AtomicUsize, Ordering};

                        static COUNTER: AtomicUsize = AtomicUsize::new(0);

                        fn record_event() {
                            // Lock-free atomic CPU instruction
                            COUNTER.fetch_add(1, Ordering::Relaxed);
                        }
                    """.trimIndent(),
                    keyPoint = "Prefer immutable data, message passing, or atomic operations over sprawling shared locks."
                )
            )
        )
    )

    val curatedSnippets: List<CodeSnippet> = listOf(
        CodeSnippet(
            id = "kt_binary_search",
            title = "Binary Search (Overflow-Safe)",
            language = "Kotlin",
            category = "DSA",
            complexity = "O(log n)",
            description = "Classic logarithmic search on a sorted IntArray with overflow-safe midpoint calculation.",
            keyTakeaway = "Always prefer lo + (hi - lo) / 2 over (lo + hi) / 2.",
            code = """
                fun binarySearch(arr: IntArray, target: Int): Int {
                    var lo = 0
                    var hi = arr.lastIndex
                    while (lo <= hi) {
                        val mid = lo + (hi - lo) / 2
                        when {
                            arr[mid] == target -> return mid
                            arr[mid] < target -> lo = mid + 1
                            else -> hi = mid - 1
                        }
                    }
                    return -1
                }
            """.trimIndent()
        ),
        CodeSnippet(
            id = "py_lru_cache",
            title = "Memoized Fibonacci (Dynamic Programming)",
            language = "Python",
            category = "DSA",
            complexity = "O(n)",
            description = "Eliminates exponential redundant recursion using top-down caching via functools.",
            keyTakeaway = "Caching subproblems drops runtime from O(2^n) down to O(n).",
            code = """
                from functools import lru_cache

                @lru_cache(maxsize=None)
                def fib(n: int) -> int:
                    if n <= 1:
                        return n
                    return fib(n - 1) + fib(n - 2)

                print([fib(i) for i in range(10)])
            """.trimIndent()
        ),
        CodeSnippet(
            id = "c_pointer_swap",
            title = "Pointer Arithmetic & In-Place Swap",
            language = "C / Systems",
            category = "Memory",
            complexity = "O(1)",
            description = "Demonstrates passing memory addresses directly so functions mutate caller variables.",
            keyTakeaway = "Pointers store memory addresses; dereferencing (*p) reads or writes that address.",
            code = """
                #include <stdio.h>

                void swap(int *a, int *b) {
                    int temp = *a;
                    *a = *b;
                    *b = temp;
                }

                int main(void) {
                    int x = 12, y = 99;
                    swap(&x, &y);
                    printf("x=%d y=%d\n", x, y);
                    return 0;
                }
            """.trimIndent()
        ),
        CodeSnippet(
            id = "py_bfs_graph",
            title = "Breadth-First Search (Shortest Path)",
            language = "Python",
            category = "DSA",
            complexity = "O(V + E)",
            description = "Explores an unweighted graph level by level using a FIFO queue to find shortest paths.",
            keyTakeaway = "Mark nodes visited when enqueuing to avoid duplicate queue entries.",
            code = """
                from collections import deque

                def bfs(graph, start):
                    visited = {start}
                    queue = deque([(start, 0)])
                    order = []

                    while queue:
                        node, dist = queue.popleft()
                        order.append((node, dist))
                        for neighbor in graph.get(node, []):
                            if neighbor not in visited:
                                visited.add(neighbor)
                                queue.append((neighbor, dist + 1))
                    return order
            """.trimIndent()
        ),
        CodeSnippet(
            id = "js_debounce",
            title = "Async Debounce Utility",
            language = "JavaScript",
            category = "Patterns",
            complexity = "O(1)",
            description = "Delays invoking expensive search or network callbacks until input pauses.",
            keyTakeaway = "Closures preserve the timer handle across repeated event bursts.",
            code = """
                function debounce(fn, delayMs = 300) {
                  let timerId;
                  return (...args) => {
                    clearTimeout(timerId);
                    timerId = setTimeout(() => {
                      fn.apply(this, args);
                    }, delayMs);
                  };
                }

                const onSearch = debounce((q) => {
                  console.log("Fetching:", q);
                }, 250);
            """.trimIndent()
        ),
        CodeSnippet(
            id = "rs_ownership",
            title = "Ownership & Safe Borrowing",
            language = "Rust",
            category = "Systems",
            complexity = "O(n)",
            description = "Computes word count without copying heap strings or relying on a garbage collector.",
            keyTakeaway = "Rust enforces either multiple shared references (&T) or one mutable reference (&mut T).",
            code = """
                fn count_words(input: &str) -> usize {
                    input.split_whitespace().count()
                }

                fn main() {
                    let note = String::from("MacNet systems lab");
                    let total = count_words(&note);
                    // `note` is still valid because we borrowed it!
                    println!("'{}' has {} words", note, total);
                }
            """.trimIndent()
        ),
        CodeSnippet(
            id = "kt_flow_state",
            title = "Coroutines Parallel Fan-Out",
            language = "Kotlin",
            category = "Concurrency",
            complexity = "O(max latency)",
            description = "Launches independent suspending requests concurrently with structured concurrency.",
            keyTakeaway = "coroutineScope ensures child tasks cancel cleanly if any sibling fails.",
            code = """
                import kotlinx.coroutines.async
                import kotlinx.coroutines.coroutineScope

                suspend fun loadDashboard(userId: String) = coroutineScope {
                    val profile = async { fetchProfile(userId) }
                    val stats = async { fetchStats(userId) }
                    Pair(profile.await(), stats.await())
                }
            """.trimIndent()
        ),
        CodeSnippet(
            id = "sql_window",
            title = "Window Ranking Query (CTE + RANK)",
            language = "SQL",
            category = "Databases",
            complexity = "O(n log n)",
            description = "Ranks top performers per category without collapsing individual rows like GROUP BY.",
            keyTakeaway = "Window functions preserve row granularity while computing partition metrics.",
            code = """
                WITH ranked_scores AS (
                    SELECT
                        user_name,
                        track,
                        score,
                        RANK() OVER (
                            PARTITION BY track
                            ORDER BY score DESC
                        ) AS track_rank
                    FROM lab_submissions
                )
                SELECT user_name, track, score
                FROM ranked_scores
                WHERE track_rank <= 3;
            """.trimIndent()
        ),
        CodeSnippet(
            id = "c_bitwise_pow2",
            title = "Power-of-Two Bit Hack",
            language = "C / Systems",
            category = "Bitwise",
            complexity = "O(1)",
            description = "Tests whether a positive integer is an exact power of two in a single CPU ALU operation.",
            keyTakeaway = "Powers of two have exactly one '1' bit, so n & (n - 1) clears it to zero.",
            code = """
                #include <stdbool.h>
                #include <stdint.h>

                bool is_power_of_two(uint32_t n) {
                    return n > 0 && (n & (n - 1)) == 0;
                }
            """.trimIndent()
        ),
        CodeSnippet(
            id = "py_quicksort",
            title = "Concise QuickSort (Divide & Conquer)",
            language = "Python",
            category = "DSA",
            complexity = "O(n log n) avg",
            description = "Illustrates recursive partitioning around a pivot element for crystal-clear study.",
            keyTakeaway = "Worst case is O(n²) with poor pivots; randomized or median-of-three fixes it.",
            code = """
                def quicksort(nums):
                    if len(nums) <= 1:
                        return nums
                    pivot = nums[len(nums) // 2]
                    left = [x for x in nums if x < pivot]
                    mid = [x for x in nums if x == pivot]
                    right = [x for x in nums if x > pivot]
                    return quicksort(left) + mid + quicksort(right)
            """.trimIndent()
        )
    )

    val codeLanguages = listOf("All", "Saved", "Kotlin", "Python", "JavaScript", "C / Systems", "Rust", "SQL")

    val starterPrompts = listOf(
        "How does a CPU branch predictor work?",
        "Explain stack vs heap memory with C & Kotlin examples",
        "Compare HashMap vs B-Tree database indexing",
        "Write binary search and explain its Big-O proof",
        "How does garbage collection differ from Rust ownership?",
        "Walk through what happens when I open a website"
    )
}
