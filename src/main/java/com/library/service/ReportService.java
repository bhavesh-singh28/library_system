package com.library.service;

import java.util.Map;

/**
 * Interface defining services for generating library reports.
 * Demonstrates Abstraction.
 */
public interface ReportService {

    /**
     * Generates a structural map of library metrics.
     * Contains counts for Total Titles, Total Copies, Available Copies, Issued Books, Overdue Books, and Total Members.
     *
     * @return Map containing statistics name and value.
     */
    Map<String, Integer> getLibraryStatistics();
}
