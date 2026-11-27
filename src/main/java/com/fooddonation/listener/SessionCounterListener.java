package com.fooddonation.listener;

import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

/**
 * Session Counter Listener - tracks active sessions.
 */
public class SessionCounterListener implements HttpSessionListener {

    /**
     * Called when a new session is created.
     */
    @Override
    public void sessionCreated(HttpSessionEvent se) {
        // Increment active session count
        Integer count = (Integer) se.getSession().getServletContext().getAttribute("activeSessions");
        if (count == null) count = 0;
        count++;
        se.getSession().getServletContext().setAttribute("activeSessions", count);
        System.out.println("[Session] New session created. Active sessions: " + count);
    }

    /**
     * Called when a session is destroyed/invalidated.
     */
    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        Integer count = (Integer) se.getSession().getServletContext().getAttribute("activeSessions");
        if (count == null || count <= 0) count = 1;
        count--;
        se.getSession().getServletContext().setAttribute("activeSessions", count);
        System.out.println("[Session] Session destroyed. Active sessions: " + count);
    }
}
