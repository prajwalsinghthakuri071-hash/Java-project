package com.fooddonation.thread;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Thread Pool Manager - manages a pool of threads for async operations.
 */
public class ThreadPoolManager {

    private static volatile ThreadPoolManager instance;
    private final ExecutorService executorService;
    private final ThreadGroup threadGroup; // ThreadGroup

    /**
     * Private constructor - Singleton.
     */
    private ThreadPoolManager() {
        // Create a ThreadGroup for all our worker threads
        this.threadGroup = new ThreadGroup("FoodDonationWorkers");
        this.executorService = Executors.newFixedThreadPool(5);
        System.out.println("[ThreadPool] Initialized with 5 threads");
    }

    /**
     * Thread-safe singleton access.
     */
    public static ThreadPoolManager getInstance() {
        if (instance == null) {
            synchronized (ThreadPoolManager.class) {
                if (instance == null) {
                    instance = new ThreadPoolManager();
                }
            }
        }
        return instance;
    }

    /**
     * Submit a task to the thread pool.
     */
    public void submit(Runnable task) {
        if (!executorService.isShutdown()) {
            executorService.submit(task);
        }
    }

    /**
     * Get active thread count in the group.
     */
    public int getActiveThreadCount() {
        return threadGroup.activeCount();
    }

    /**
     * Shutdown the thread pool gracefully.
     */
    public void shutdown() {
        System.out.println("[ThreadPool] Shutting down...");
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
        System.out.println("[ThreadPool] Shut down complete.");
    }
}
