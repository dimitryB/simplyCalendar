package com.kitten.offlinecalendar.util.csv;

import com.kitten.offlinecalendar.domain.model.EventInstance;
import com.kitten.offlinecalendar.util.datetime.TimeUtil;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.util.List;

public class CsvWriter {
    public File write(File outputFile, List<EventInstance> instances) throws Exception {
        File parent = outputFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(outputFile), "UTF-8"));
        try {
            writer.write("occurrence_start_local,occurrence_end_local,all_day,type,title,notes,series_id,timezone_id");
            writer.newLine();
            for (EventInstance instance : instances) {
                String start = TimeUtil.formatCsvDateTime(instance.occurrenceStartUtcMillis, instance.timezoneId, instance.allDay);
                String end = instance.occurrenceEndUtcMillis == null ? "" : TimeUtil.formatCsvDateTime(instance.occurrenceEndUtcMillis, instance.timezoneId, instance.allDay);
                writer.write(csv(start));
                writer.write(',');
                writer.write(csv(end));
                writer.write(',');
                writer.write(csv(instance.allDay ? "1" : "0"));
                writer.write(',');
                writer.write(csv(instance.type.name()));
                writer.write(',');
                writer.write(csv(instance.title));
                writer.write(',');
                writer.write(csv(instance.notes));
                writer.write(',');
                writer.write(csv(String.valueOf(instance.seriesId)));
                writer.write(',');
                writer.write(csv(instance.timezoneId));
                writer.newLine();
            }
        } finally {
            writer.close();
        }
        return outputFile;
    }

    private String csv(String value) {
        if (value == null) {
            value = "";
        }
        boolean quote = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        if (quote) {
            value = value.replace("\"", "\"\"");
            return "\"" + value + "\"";
        }
        return value;
    }
}
