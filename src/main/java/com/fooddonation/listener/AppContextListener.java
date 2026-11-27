package com.fooddonation.listener;

import com.fooddonation.thread.DonationExpiryChecker;
import com.fooddonation.thread.ThreadPoolManager;
import com.fooddonation.util.DatabaseConnection;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

/**
 * Application Context Listener - initializes and cleans up application resources.
 */
public class AppContextListener implements ServletContextListener {

    private DonationExpiryChecker expiryChecker;

    /**
     * Called when the application starts.
     */
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("========================================");
        System.out.println("  Food Donation Platform - Starting Up");
        System.out.println("========================================");

        ServletContext context = sce.getServletContext();

        // Read context parameters
        String appName = context.getInitParameter("appName");
        String appVersion = context.getInitParameter("appVersion");
        String dbUrl = context.getInitParameter("dbUrl");
        String dbUser = context.getInitParameter("dbUser");
        String dbPassword = context.getInitParameter("dbPassword");

        System.out.println("[App] " + appName + " v" + appVersion);

        // Initialize database
        DatabaseConnection dbConn = DatabaseConnection.getInstance();
        if (dbUrl != null) {
            dbConn.configure(dbUrl, dbUser, dbPassword != null ? dbPassword : "");
        }
        dbConn.initializeDatabase();

        // Store app info in ServletContext
        context.setAttribute("appName", appName);
        context.setAttribute("appVersion", appVersion);
        context.setAttribute("activeSessions", 0);

        // Start background expiry checker thread
        expiryChecker = new DonationExpiryChecker(60000); // Check every 60 seconds
        expiryChecker.start();

        // Initialize thread pool
        ThreadPoolManager.getInstance();

        System.out.println("[App] Application started successfully!");
    }

    /**
     * Called when the application shuts down.
     */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("[App] Shutting down...");

        // Stop background thread
        if (expiryChecker != null) {
            expiryChecker.stopChecker();
        }

        // Shutdown thread pool
        ThreadPoolManager.getInstance().shutdown();

        System.out.println("[App] Application stopped.");
    }
}
