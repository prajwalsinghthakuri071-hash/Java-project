<%--
  Footer component included across all JSP pages.
--%>
</main>
<footer>
    <div style="max-width: 1200px; margin: 0 auto; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1rem;">
        <div>
            <strong><%= application.getAttribute("appName") != null ? application.getAttribute("appName") : "Food Donation Platform" %></strong>
            &copy; 2026-27 | Major Project for MCA (Java Programming - CSEG7031)
        </div>
        <div style="font-size: 0.8rem; color: #6b7280;">
            Active Sessions: <%= application.getAttribute("activeSessions") != null ? application.getAttribute("activeSessions") : 0 %>

        </div>
    </div>
</footer>
</body>
</html>
