package com.fooddonation.thread;

import java.util.List;

import com.fooddonation.dao.DonationDAO;
import com.fooddonation.factory.DAOFactory;
import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.FoodDonation;
import com.fooddonation.service.NotificationService;

/**
 * Background thread to check for expired donations.
 *
 * Demonstrates: Thread class extension, daemon threads, thread scheduling,
 * synchronization, wait/notify, thread lifecycle
 */
public class DonationExpiryChecker extends Thread {

    private volatile boolean running = true; // volatile for thread visibility
    private final long checkIntervalMs;
    private final Object lock = new Object(); // Lock object for wait/notify

    /**
     * Constructor. Demonstrates: Unit IV - Thread configuration
     */
    @SuppressWarnings("this-escape")
    public DonationExpiryChecker(long checkIntervalMs) {
        super("DonationExpiryChecker");
        this.checkIntervalMs = checkIntervalMs;
        setDaemon(true); // daemon thread (won't prevent JVM shutdown)
        setPriority(Thread.MIN_PRIORITY); // - thread priority/scheduling
    }

    /**
     * Main thread execution loop. Demonstrates: Unit IV - Thread execution,
     * wait/notify, synchronization
     */
    @Override
    public void run() {
        System.out.println("[" + getName() + "] Started - checking for expired donations...");

        while (running) {
            try {
                checkExpiredDonations();

                // Use wait instead of sleep for interruptibility
                synchronized (lock) {
                    lock.wait(checkIntervalMs); // Wait with timeout
                }

            } catch (InterruptedException e) {
                // Ending thread execution
                Thread.currentThread().interrupt();
                System.out.println("[" + getName() + "] Interrupted, stopping...");
                break;
            } catch (Exception e) {
                // Threads and exceptions
                System.err.println("[" + getName() + "] Error: " + e.getMessage());
            }
        }

        System.out.println("[" + getName() + "] Stopped.");
    }

    /**
     * Check and mark expired donations. Demonstrates: - Synchronization,
     * thread-safe operations
     */
    private synchronized void checkExpiredDonations() {
        try {
            DonationDAO donationDAO = DAOFactory.getDonationDAO();
            List<FoodDonation> expired = donationDAO.findExpired();

            if (!expired.isEmpty()) {
                System.out.println("[" + getName() + "] Found " + expired.size() + " expired donations.");

                NotificationService notifService = new NotificationService();
                for (FoodDonation donation : expired) {
                    // Update status to EXPIRED
                    donationDAO.updateStatus(donation.getId(), DonationStatus.EXPIRED);

                    // Notify donor
                    notifService.notifyAsync(donation.getDonorId(),
                            "Donation Expired",
                            "Your donation '" + donation.getFoodName() + "' has expired.");
                }
            }
        } catch (com.fooddonation.exception.FoodDonationException | RuntimeException e) {
            System.err.println("[" + getName() + "] Error checking expired: " + e.getMessage());
        }
    }

    /**
     * Stop the thread gracefully. Demonstrates: Unit IV - Ending thread
     * execution, notify
     */
    public void stopChecker() {
        running = false;
        synchronized (lock) {
            lock.notifyAll(); // Wake up waiting thread
        }
        this.interrupt();
    }
}
