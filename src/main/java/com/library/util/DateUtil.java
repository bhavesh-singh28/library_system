package com.library.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Utility class for common date operations, translations, and duration calculations.
 */
public class DateUtil {

    private static final String DATE_FORMAT = "yyyy-MM-dd";

    /**
     * Parses a string in yyyy-MM-dd format into a java.util.Date.
     *
     * @param dateStr The string representation of a date.
     * @return The parsed java.util.Date.
     * @throws ParseException If the format is invalid.
     */
    public static Date parseDate(String dateStr) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
        sdf.setLenient(false);
        return sdf.parse(dateStr);
    }

    /**
     * Formats a java.util.Date or java.sql.Date into a string in yyyy-MM-dd format.
     */
    public static String formatDate(Date date) {
        if (date == null) {
            return "N/A";
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
        return sdf.format(date);
    }

    /**
     * Converts a java.util.Date into a java.sql.Date.
     */
    public static java.sql.Date toSqlDate(Date date) {
        if (date == null) {
            return null;
        }
        return new java.sql.Date(date.getTime());
    }

    /**
     * Converts a java.sql.Date into a java.util.Date.
     */
    public static Date toUtilDate(java.sql.Date sqlDate) {
        if (sqlDate == null) {
            return null;
        }
        return new Date(sqlDate.getTime());
    }

    /**
     * Adds a specified number of days to a date.
     */
    public static Date addDays(Date date, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_MONTH, days);
        return cal.getTime();
    }

    /**
     * Calculates the number of days between two dates. Returns 0 if endDate is before or equal to startDate.
     */
    public static int getDaysBetween(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        // Normalize to midnight for accurate day calculations
        Calendar start = Calendar.getInstance();
        start.setTime(startDate);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar end = Calendar.getInstance();
        end.setTime(endDate);
        end.set(Calendar.HOUR_OF_DAY, 0);
        end.set(Calendar.MINUTE, 0);
        end.set(Calendar.SECOND, 0);
        end.set(Calendar.MILLISECOND, 0);

        long diff = end.getTimeInMillis() - start.getTimeInMillis();
        if (diff <= 0) {
            return 0;
        }
        return (int) (diff / (1000 * 60 * 60 * 24));
    }
}
