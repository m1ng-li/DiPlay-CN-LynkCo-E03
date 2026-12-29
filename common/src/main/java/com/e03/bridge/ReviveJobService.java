package com.e03.bridge;

import android.app.job.JobParameters;
import android.app.job.JobService;
import android.content.Context;
import android.os.SystemClock;

public class ReviveJobService extends JobService {
    @Override // android.app.job.JobService
    public boolean onStartJob(JobParameters jobParameters) {
        try {
            Context applicationContext = getApplicationContext();
            DimBridge.logExternal("job: onStartJob id=" + jobParameters.getJobId());
            if (jobParameters.getJobId() == 1002) {
                long jElapsedRealtime = SystemClock.elapsedRealtime();
                DimBridge.logExternal("job: boot-trigger uptime=" + jElapsedRealtime);
                if (jElapsedRealtime < 300000) {
                    DimBridge.install(applicationContext);
                    DimBridge.onBootBroadcast();
                }
                DimBridge.rearmBootJob();
                return false;
            }
            DimBridge.install(applicationContext);
            return false;
        } catch (Throwable th) {
            DimBridge.logExternal("job: EX " + th);
            return false;
        }
    }

    @Override // android.app.job.JobService
    public boolean onStopJob(JobParameters jobParameters) {
        return true;
    }
}
