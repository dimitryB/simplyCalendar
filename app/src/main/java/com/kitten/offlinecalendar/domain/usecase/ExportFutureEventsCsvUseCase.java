package com.kitten.offlinecalendar.domain.usecase;

import android.content.Context;

import com.kitten.offlinecalendar.data.repository.EventRepository;
import com.kitten.offlinecalendar.domain.model.EventInstance;
import com.kitten.offlinecalendar.util.csv.CsvWriter;
import com.kitten.offlinecalendar.util.datetime.TimeUtil;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class ExportFutureEventsCsvUseCase {
    private final EventRepository repository;
    private final CsvWriter csvWriter;

    public ExportFutureEventsCsvUseCase(EventRepository repository, CsvWriter csvWriter) {
        this.repository = repository;
        this.csvWriter = csvWriter;
    }

    public File execute(Context context, int horizonDays) throws Exception {
        long now = TimeUtil.nowUtcMillis();
        long end = now + (Math.max(1, horizonDays) * 24L * 60L * 60L * 1000L);
        List<EventInstance> instances = repository.getEventsForRange(now, end);

        File exportsDir = new File(context.getCacheDir(), "exports");
        if (!exportsDir.exists()) {
            exportsDir.mkdirs();
        }

        SimpleDateFormat fileNameFormat = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US);
        fileNameFormat.setTimeZone(TimeZone.getDefault());
        String fileName = "calendar_export_" + fileNameFormat.format(new Date()) + ".csv";
        File output = new File(exportsDir, fileName);
        return csvWriter.write(output, instances);
    }
}
