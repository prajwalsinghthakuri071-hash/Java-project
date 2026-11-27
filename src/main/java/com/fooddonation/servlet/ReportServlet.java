package com.fooddonation.servlet;

import com.fooddonation.service.ReportService;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * Report Servlet - generates reports.
 */
@SuppressWarnings("serial")
public class ReportServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private transient ReportService reportService;
    private String reportFormat; // from ServletConfig init-param

    /**
     * Init with ServletConfig.
     */
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        reportService = new ReportService();

        // Read init parameter from web.xml
        reportFormat = config.getInitParameter("reportFormat");
        if (reportFormat == null) reportFormat = "HTML";

        System.out.println("[ReportServlet] Initialized with format: " + reportFormat);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String format = request.getParameter("format");
        if (format == null) format = reportFormat;

        try {
            if ("TEXT".equalsIgnoreCase(format)) {
                // Plain text report
                response.setContentType("text/plain");
                PrintWriter out = response.getWriter();
                out.println(reportService.generateSummaryReport());
            } else {
                // HTML report via JSP
                Map<String, Integer> stats = reportService.getStatistics();
                request.setAttribute("stats", stats);

                Map<String, Integer> categoryDist = reportService.getCategoryDistribution();
                request.setAttribute("categoryDistribution", categoryDist);

                request.setAttribute("recentDonations", reportService.getRecentDonations(10));

                request.getRequestDispatcher("/jsp/reports.jsp").forward(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("error", "Error generating report: " + e.getMessage());
            request.getRequestDispatcher("/jsp/reports.jsp").forward(request, response);
        }
    }
}
