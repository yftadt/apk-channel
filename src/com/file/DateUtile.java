package com.file;

import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtile {
    public static String getTimeYMDHMS(Date date) {
        return getTime(date, "yyyy-MM-dd HH:mm:ss");
    }

    public static String getTime(String format) {
        return getTime(null, format);
    }

    public static String getTime(Date date, String format) {
        if (date == null) {
            date = new Date();
        }
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        // 格式化日期
        String formattedDate = sdf.format(date);
        return formattedDate;
    }

}
