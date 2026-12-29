package com.e03.bridge;

import android.app.Activity;
import android.app.Instrumentation;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import android.app.ActivityManager;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.SystemClock;
import android.os.UserManager;
import android.util.Log;
import android.view.KeyEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class DimBridge {
    private static final int AP_ENABLED = 13;
    private static final int AP_ENABLING = 12;
    private static final int ARROW_DEST = 17;
    private static final int ARROW_LEFT_SIDE = 28;
    private static final int ARROW_RIGHT_SIDE = 27;
    private static final int ARROW_ROUND = 15;
    private static final int ARROW_STRAIGHT = 1;
    private static final int ARROW_TURN_BACK_L = 2;
    private static final int ARROW_TURN_BACK_R = 3;
    private static final int ARROW_TURN_L = 7;
    private static final int ARROW_TURN_L_D = 9;
    private static final int ARROW_TURN_L_T = 5;
    private static final int ARROW_TURN_R = 6;
    private static final int ARROW_TURN_R_D = 8;
    private static final int ARROW_TURN_R_T = 4;
    private static final int ARROW_W_DEST = 115;
    private static final int ARROW_W_EXIT_BASE = 120;
    private static final int ARROW_W_FORK = 112;
    private static final int ARROW_W_L90 = 102;
    private static final int ARROW_W_L_SHARP = 106;
    private static final int ARROW_W_PARK = 113;
    private static final int ARROW_W_R90 = 103;
    private static final int ARROW_W_ROUND = 111;
    private static final int ARROW_W_R_SHARP = 107;
    private static final int ARROW_W_SL = 104;
    private static final int ARROW_W_SR = 105;
    private static final int ARROW_W_STRAIGHT = 109;
    private static final int ARROW_W_TOLL = 114;
    private static final int ARROW_W_TUNNEL = 116;
    private static final int ARROW_W_U_L = 108;
    private static final int ARROW_W_U_R = 119;
    public static final int BOOT_JOB_ID = 1002;
    private static final String CARPLAY_UI_PKG = "com.tencent.wecarflow";
    private static final String CLS_ADAPTER_STUB = "com.ecarx.dim_interaction.bussiness.bean.IAdapterDI$Stub";
    private static final String CLS_DI_SERVER = "com.ecarx.dim_interaction.server.DiServer";
    private static final String CLS_GLANCE = "com.shilapi.xcertplay.glance.CarPlayGlance";
    private static final String CLS_MEDIA = "com.ecarx.dim_interaction.bussiness.bean.Media";
    private static final String CLS_MEDIA_I = "com.ecarx.dim_interaction.bussiness.bean.IMediaDI";
    private static final String CLS_NAVI = "com.ecarx.dim_interaction.bussiness.bean.INavigationDI";
    private static final String CLS_TURN = "com.ecarx.dim_interaction.bussiness.bean.Turn";
    private static final String KEY_IFACE = "ecarx.xsf.inputservice.IInputService";
    private static final String KEY_SVC_CLS = "ecarx.xsf.inputservice.InputService";
    private static final String KEY_SVC_PKG = "ecarx.xsf.inputservice";
    private static final String MEDIA_KEY_REL = "ecarx.xsf.mediacenter.MediaKeyReceiver";
    private static final String MEDIA_PKG = "ecarx.xsf.mediacenter";
    private static final int MEDIA_PLAY_STATE_PLAY = 1;
    private static final int MEDIA_TYPE_ONLINE = 6;
    private static final String PKG_DIM = "com.ecarx.dim_interaction";
    private static final long POLL_MS = 400;
    public static final int REVIVE_JOB_ID = 1001;
    private static final String TAG = "E03DimBridge";
    private static volatile Object adapterIface;
    private static Context appCtx;
    private static volatile boolean binding;
    private static String lastCoverDir;
    private static String lastCoverPath;
    private static String lastCoverSig;
    private static String lastMediaKey;
    private static int lastNavDist;
    private static String lastNavKey;
    private static long lastNavLogMs;
    private static boolean lastNavOn;
    private static long lastNavPushMs;
    private static Long lastNavRemainM;
    private static Long lastNavRemainS;
    private static String lastNavRoad;
    private static int lastNavSide;
    private static int lastNavType;
    private static boolean lastNavValid;
    private static long lastProgressAt;
    private static volatile boolean loopStarted;
    private static Class<?> mediaCls;
    private static Class<?> mediaICls;
    private static volatile Object mediaIface;
    private static int navOffTicks;
    private static Class<?> naviCls;
    private static volatile Object naviIface;
    private static volatile boolean sweeping;
    private static Class<?> turnCls;
    private static final Map<String, Integer> turnConsts = new HashMap();
    private static final Map<String, Integer> mediaConsts = new HashMap();
    private static long lastProgressMs = -1;
    private static boolean autoWirelessDone = false;
    private static volatile boolean reviveStarted = false;
    public static volatile boolean lockedBoot = false;
    private static volatile boolean keyInjectStarted = false;
    private static volatile int mediaKeyState = -1;
    private static volatile String fgCache = "";
    private static volatile long fgCacheAt = 0;
    private static volatile boolean guardStarted = false;
    private static volatile String lastFg = "";
    private static final int MEDIA_PLAY_STATE_PAUSE = 0;
    private static volatile int carplayMiss = MEDIA_PLAY_STATE_PAUSE;
    private static volatile boolean npSeen = false;
    private static volatile boolean btReleased = false;

    static /* synthetic */ int access$808() {
        int i = carplayMiss;
        carplayMiss = i + 1;
        return i;
    }

    private DimBridge() {
    }

    public static void install(Context context) {
        Context contextCreateDeviceProtectedStorageContext;
        if (context == null) {
            return;
        }
        try {
            if (appCtx == null) {
                appCtx = context.getApplicationContext();
                if (appCtx == null) {
                    appCtx = context;
                }
                try {
                    UserManager userManager = (UserManager) appCtx.getSystemService("user");
                    if (userManager != null && !userManager.isUserUnlocked() && (contextCreateDeviceProtectedStorageContext = appCtx.createDeviceProtectedStorageContext()) != null) {
                        appCtx = contextCreateDeviceProtectedStorageContext;
                        lockedBoot = true;
                    }
                } catch (Throwable th) {
                }
                log("install, ctx=" + appCtx.getPackageName() + " locked=" + lockedBoot);
                // 开源构建，无需激活或固定签名校验
                applyDefaultPrefs();
                bindDim();
                startLoop();
                startHotspotLater();
                startReviveLoop();
                registerSweep();
                scheduleReviveJob();
                scheduleBootJob();
                startKeyInjectLoop();
                startMediaKeyGuard();
                new Thread(new Runnable() { // from class: com.e03.bridge.DimBridge.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            Thread.sleep(6000L);
                        } catch (Throwable th2) {
                        }
                    }
                }).start();
            }
        } catch (Throwable th2) {
            log("install EX " + th2);
        }
    }

    public static void scheduleReviveJob() {
        try {
            JobScheduler jobScheduler = (JobScheduler) appCtx.getSystemService("jobscheduler");
            if (jobScheduler == null) {
                log("job: no scheduler");
                return;
            }
            if (jobScheduler.getPendingJob(REVIVE_JOB_ID) != null) {
                log("job: already scheduled, skip");
                return;
            }
            log("job: schedule persisted 15min ret=" + jobScheduler.schedule(new JobInfo.Builder(REVIVE_JOB_ID, new ComponentName(appCtx.getPackageName(), "com.e03.bridge.ReviveJobService")).setPersisted(true).setPeriodic(900000L).build()));
        } catch (Throwable th) {
            log("job: schedule EX " + th);
        }
    }

    public static void scheduleBootJob() {
        try {
            JobScheduler jobScheduler = (JobScheduler) appCtx.getSystemService("jobscheduler");
            if (jobScheduler == null) {
                return;
            }
            jobScheduler.cancel(BOOT_JOB_ID);
            log("bootjob: schedule one-shot ret=" + jobScheduler.schedule(new JobInfo.Builder(BOOT_JOB_ID, new ComponentName(appCtx.getPackageName(), "com.e03.bridge.ReviveJobService")).setPersisted(true).setMinimumLatency(30000L).build()));
        } catch (Throwable th) {
            log("bootjob: EX " + th);
        }
    }

    public static void rearmBootJob() {
        try {
            JobScheduler jobScheduler = (JobScheduler) appCtx.getSystemService("jobscheduler");
            if (jobScheduler == null) {
                return;
            }
            jobScheduler.cancel(BOOT_JOB_ID);
            log("bootjob: re-arm ret=" + jobScheduler.schedule(new JobInfo.Builder(BOOT_JOB_ID, new ComponentName(appCtx.getPackageName(), "com.e03.bridge.ReviveJobService")).setPersisted(true).setMinimumLatency(30000L).build()));
        } catch (Throwable th) {
            log("bootjob: re-arm EX " + th);
        }
    }

    public static void autoWirelessOnce() {
    }

    public static void autoWirelessWhenReady(final Activity activity) {
        if (activity == null || autoWirelessDone) {
            return;
        }
        autoWirelessDone = true;
        if (SystemClock.elapsedRealtime() > 360000) {
            log("auto: not boot window, skip wireless");
        } else {
            new Thread(new Runnable() { // from class: com.e03.bridge.DimBridge.2
                @Override // java.lang.Runnable
                public void run() {
                    final boolean z = false;
                    for (int i = DimBridge.MEDIA_PLAY_STATE_PAUSE; i < 45; i++) {
                        int iApState = DimBridge.apState();
                        if (iApState == DimBridge.AP_ENABLED || iApState == DimBridge.AP_ENABLING) {
                            z = true;
                            break;
                        }
                        try {
                            Thread.sleep(1000L);
                        } catch (Throwable th) {
                        }
                    }
                    try {
                        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.e03.bridge.DimBridge.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                try {
                                    Method declaredMethod = activity.getClass().getDeclaredMethod("startLynkConnection", Boolean.TYPE);
                                    declaredMethod.setAccessible(true);
                                    declaredMethod.invoke(activity, true);
                                    DimBridge.log("auto: wireless connect (hotspot ready=" + z + ")");
                                } catch (Throwable th2) {
                                    DimBridge.log("auto: wireless EX " + th2);
                                }
                            }
                        });
                    } catch (Throwable th2) {
                        DimBridge.log("auto: post EX " + th2);
                    }
                }
            }, "e03-auto-wireless").start();
        }
    }

    public static void pullUi(String str) {
        try {
            // 开源构建，直接拉起主界面
            if (uiVisible()) {
                log("pull UI (" + str + "): already visible");
                return;
            }
            Intent intent = new Intent();
            intent.setClassName(appCtx.getPackageName(), "com.shilapi.xcertplay.DiPlayActivity");
            intent.addFlags(335544320);
            appCtx.startActivity(intent);
            log("pull UI (" + str + ")");
        } catch (Throwable th) {
            log("pull UI (" + str + ") EX " + th);
        }
    }

    private static void applyDefaultPrefs() {
        if (lockedBoot) {
            return;
        }
        try {
            boolean z = false;
            SharedPreferences sharedPreferences = appCtx.getSharedPreferences("xcertplay_airplay", MEDIA_PLAY_STATE_PAUSE);
            if (!sharedPreferences.contains("advanced_audio_channel_mapping")) {
                sharedPreferences.edit().putBoolean("advanced_audio_channel_mapping", true).apply();
                z = true;
            }
            if (z) {
                log("default prefs applied: advanced_audio_channel_mapping=true");
            }
        } catch (Throwable th) {
            log("default prefs EX " + th);
        }
    }

    public static void onBootBroadcast() {
        boolean z = true;
        try {
            z = appCtx.getSharedPreferences("xcertplay_airplay", MEDIA_PLAY_STATE_PAUSE).getBoolean("auto_start_on_boot", true);
        } catch (Throwable th) {
            log("boot: pref unreadable (locked?), 默认当 true: " + th);
        }
        log("boot broadcast, auto=" + z + " locked=" + lockedBoot);
        scheduleReviveJob();
        if (!z) {
            return;
        }
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (jElapsedRealtime < 300000) {
            pullUi("boot");
            return;
        }
        log("boot: skip pull, uptime=" + jElapsedRealtime);
    }

    private static void startReviveLoop() {
        if (reviveStarted) {
            return;
        }
        reviveStarted = true;
        Thread thread = new Thread(new Runnable() { // from class: com.e03.bridge.DimBridge.3
            /* JADX INFO: Infinite loop detected, blocks: 31, insns: 0 */
            @Override // java.lang.Runnable
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(15000L);
                    } catch (Throwable th) {
                    }
                    try {
                        if (DimBridge.autoStartOnBoot() && SystemClock.elapsedRealtime() <= 360000 && !DimBridge.uiVisible()) {
                            Intent intent = new Intent();
                            intent.setClassName(DimBridge.appCtx.getPackageName(), "com.shilapi.xcertplay.DiPlayActivity");
                            intent.addFlags(335544320);
                            DimBridge.appCtx.startActivity(intent);
                            DimBridge.log("guard: pull UI (activity absent)");
                        }
                    } catch (Throwable th2) {
                        DimBridge.log("guard: pull EX " + th2);
                    }
                }
            }
        }, "e03-guard");
        thread.setDaemon(true);
        thread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean autoStartOnBoot() {
        try {
            return appCtx.getSharedPreferences("xcertplay_airplay", MEDIA_PLAY_STATE_PAUSE).getBoolean("auto_start_on_boot", true);
        } catch (Throwable th) {
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean uiVisible() {
        ComponentName componentName;
        try {
            List<ActivityManager.RunningTaskInfo> runningTasks = ((ActivityManager) appCtx.getSystemService("activity")).getRunningTasks(1);
            if (runningTasks != null && !runningTasks.isEmpty() && (componentName = runningTasks.get(MEDIA_PLAY_STATE_PAUSE).topActivity) != null && appCtx.getPackageName().equals(componentName.getPackageName())) {
                return true;
            }
        } catch (Throwable th) {
        }
        try {
            List<ActivityManager.RunningAppProcessInfo> runningAppProcesses = ((ActivityManager) appCtx.getSystemService("activity")).getRunningAppProcesses();
            if (runningAppProcesses != null) {
                for (int i = MEDIA_PLAY_STATE_PAUSE; i < runningAppProcesses.size(); i++) {
                    ActivityManager.RunningAppProcessInfo runningAppProcessInfo = runningAppProcesses.get(i);
                    if (runningAppProcessInfo != null && appCtx.getPackageName().equals(runningAppProcessInfo.processName)) {
                        return runningAppProcessInfo.importance <= 200;
                    }
                }
            }
        } catch (Throwable th2) {
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:22:0x005a  */
    public static String foregroundPackage() {
        String packageName;
        List<ActivityManager.RunningTaskInfo> runningTasks;
        ActivityManager.RunningTaskInfo runningTaskInfo;
        Object systemService;
        String packageName2;
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - fgCacheAt < POLL_MS) {
            return fgCache;
        }
        Context context = appCtx;
        String str = "";
        if (context != null) {
            try {
                ActivityManager activityManager = (ActivityManager) context.getSystemService("activity");
                if (activityManager != null && (runningTasks = activityManager.getRunningTasks(1)) != null && !runningTasks.isEmpty() && (runningTaskInfo = runningTasks.get(MEDIA_PLAY_STATE_PAUSE)) != null && runningTaskInfo.topActivity != null) {
                    packageName = runningTaskInfo.topActivity.getPackageName();
                } else {
                    packageName = "";
                }
            } catch (Throwable th) {
                log("fg tasks EX " + th);
                packageName = "";
            }
        } else {
            packageName = "";
        }
        if (packageName.length() == 0) {
            if (context == null) {
                systemService = null;
            } else {
                try {
                    systemService = context.getSystemService("usagestats");
                } catch (Throwable th2) {
                    log("fg EX " + th2);
                }
            }
            if (systemService != null) {
                UsageEvents usageEventsQueryEvents = ((UsageStatsManager) systemService).queryEvents(jCurrentTimeMillis - 30000, jCurrentTimeMillis);
                UsageEvents.Event event = new UsageEvents.Event();
                while (usageEventsQueryEvents.hasNextEvent()) {
                    usageEventsQueryEvents.getNextEvent(event);
                    if (event.getEventType() == 1 && (packageName2 = event.getPackageName()) != null && packageName2.length() > 0) {
                        str = packageName2;
                    }
                }
                packageName = str;
            }
        }
        fgCache = packageName;
        fgCacheAt = jCurrentTimeMillis;
        return packageName;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isMediaCenterFront() {
        return MEDIA_PKG.equals(foregroundPackage());
    }

    private static List<MediaController> carplayControllers() {
        List<MediaController> activeSessions;
        ArrayList arrayList = new ArrayList();
        Context context = appCtx;
        if (context == null) {
            return arrayList;
        }
        try {
            Object systemService = context.getSystemService("media_session");
            if (systemService == null || (activeSessions = ((MediaSessionManager) systemService).getActiveSessions(null)) == null) {
                return arrayList;
            }
            String packageName = context.getPackageName();
            for (MediaController mediaController : activeSessions) {
                if (mediaController != null) {
                    String packageName2 = mediaController.getPackageName();
                    if (packageName.equals(packageName2) || CARPLAY_UI_PKG.equals(packageName2)) {
                        arrayList.add(mediaController);
                    }
                }
            }
        } catch (Throwable th) {
            log("own session EX " + th);
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static MediaController primaryCarplayController() {
        List<MediaController> listCarplayControllers = carplayControllers();
        MediaController mediaController = null;
        if (listCarplayControllers == null || listCarplayControllers.isEmpty()) {
            return null;
        }
        Context context = appCtx;
        String packageName = context == null ? "" : context.getPackageName();
        MediaController mediaController2 = null;
        for (MediaController mediaController3 : listCarplayControllers) {
            try {
                PlaybackState playbackState = mediaController3.getPlaybackState();
                if (playbackState != null && playbackState.getState() == ARROW_TURN_BACK_R) {
                    return mediaController3;
                }
            } catch (Throwable th) {
            }
            if (packageName.equals(mediaController3.getPackageName())) {
                if (mediaController == null) {
                    mediaController = mediaController3;
                }
            } else if (mediaController2 == null) {
                mediaController2 = mediaController3;
            }
        }
        return mediaController != null ? mediaController : mediaController2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:37:0x00b9 A[Catch: all -> 0x00e5, TryCatch #2 {, blocks: (B:8:0x000a, B:12:0x0010, B:37:0x00b9, B:41:0x00cc, B:34:0x00a2, B:24:0x0033, B:27:0x004a, B:31:0x005b, B:17:0x0018, B:21:0x002c), top: B:51:0x000a, inners: #0, #1 }] */
    /* JADX WARN: Code duplicated, block: B:39:0x00c7  */
    /* JADX WARN: Code duplicated, block: B:40:0x00ca  */
    public static synchronized void setMediaKeyReceiver(boolean z, String str) {
        boolean z2;
        String str2;
        boolean z3 = true;
        int i = z ? MEDIA_PLAY_STATE_PAUSE : 1;
        if (mediaKeyState == i) {
            return;
        }
        if (appCtx == null) {
            return;
        }
        try {
            appCtx.getPackageManager().setComponentEnabledSetting(new ComponentName(MEDIA_PKG, MEDIA_KEY_REL), z ? 1 : ARROW_TURN_BACK_L, 1);
            z2 = true;
        } catch (Throwable th) {
            log("guard set EX " + th);
            z2 = false;
        }
        if (!z2) {
            try {
                StringBuilder sb = new StringBuilder();
                sb.append("pm ");
                sb.append(z ? "enable " : "disable ");
                sb.append(MEDIA_PKG);
                sb.append("/");
                sb.append(MEDIA_KEY_REL);
                String string = sb.toString();
                Runtime.getRuntime().exec(new String[]{"/system/bin/sh", "-c", "su -c \"" + string + "\""}).waitFor();
            } catch (Throwable th2) {
                log("guard su EX " + th2);
                z3 = z2;
            }
            if (z3) {
                mediaKeyState = i;
                StringBuilder sb2 = new StringBuilder();
                sb2.append("guard mediakey ");
                if (z) {
                    str2 = "ENABLED";
                } else {
                    str2 = "DISABLED";
                }
                sb2.append(str2);
                sb2.append(" (");
                sb2.append(str);
                sb2.append(")");
                log(sb2.toString());
            }
            return;
        }
        z3 = z2;
        if (z3) {
            mediaKeyState = i;
            StringBuilder sb3 = new StringBuilder();
            sb3.append("guard mediakey ");
            if (z) {
                str2 = "ENABLED";
            } else {
                str2 = "DISABLED";
            }
            sb3.append(str2);
            sb3.append(" (");
            sb3.append(str);
            sb3.append(")");
            log(sb3.toString());
        }
        return;
        throw th;
    }

    private static void startMediaKeyGuard() {
        if (guardStarted) {
            return;
        }
        guardStarted = true;
        new Thread(new Runnable() { // from class: com.e03.bridge.DimBridge.4
            /* JADX INFO: Infinite loop detected, blocks: 38, insns: 0 */
            @Override // java.lang.Runnable
            public void run() {
                while (true) {
                    try {
                        String strForegroundPackage = DimBridge.foregroundPackage();
                        boolean zEquals = DimBridge.MEDIA_PKG.equals(strForegroundPackage);
                        if (!strForegroundPackage.equals(DimBridge.lastFg)) {
                            String unused = DimBridge.lastFg = strForegroundPackage;
                            StringBuilder sb = new StringBuilder();
                            sb.append("fg -> ");
                            sb.append(strForegroundPackage.length() == 0 ? "?" : strForegroundPackage);
                            DimBridge.log(sb.toString());
                        }
                        boolean z = true;
                        if (DimBridge.primaryCarplayController() != null) {
                            int unused2 = DimBridge.carplayMiss = DimBridge.MEDIA_PLAY_STATE_PAUSE;
                        } else {
                            DimBridge.access$808();
                        }
                        boolean z2 = DimBridge.carplayMiss < DimBridge.ARROW_TURN_BACK_R;
                        if (!zEquals && z2) {
                            z = false;
                        }
                        StringBuilder sb2 = new StringBuilder();
                        sb2.append("fg=");
                        if (strForegroundPackage.length() == 0) {
                            strForegroundPackage = "?";
                        }
                        sb2.append(strForegroundPackage);
                        sb2.append(" carplay=");
                        sb2.append(z2);
                        DimBridge.setMediaKeyReceiver(z, sb2.toString());
                    } catch (Throwable th) {
                    }
                    try {
                        Thread.sleep(800L);
                    } catch (Throwable th2) {
                    }
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean sendToOwnSession(int i) {
        MediaController mediaControllerPrimaryCarplayController = primaryCarplayController();
        if (mediaControllerPrimaryCarplayController == null) {
            log("keyinject: no carplay session, fallback global");
            return false;
        }
        try {
            long jUptimeMillis = SystemClock.uptimeMillis();
            mediaControllerPrimaryCarplayController.dispatchMediaButtonEvent(new KeyEvent(jUptimeMillis, jUptimeMillis, MEDIA_PLAY_STATE_PAUSE, i, MEDIA_PLAY_STATE_PAUSE));
            mediaControllerPrimaryCarplayController.dispatchMediaButtonEvent(new KeyEvent(jUptimeMillis, jUptimeMillis + 1, 1, i, MEDIA_PLAY_STATE_PAUSE));
            log("keyinject -> " + mediaControllerPrimaryCarplayController.getPackageName());
            return true;
        } catch (Throwable th) {
            log("keyinject session EX " + th);
            return false;
        }
    }

    private static void startKeyInjectLoop() {
        if (keyInjectStarted) {
            return;
        }
        keyInjectStarted = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    android.os.Process.setThreadPriority(-10);
                } catch (Throwable ignored) {
                }
                int round = 0;
                long lastInjectMs = 0L;
                while (true) {
                    Process proc = null;
                    try {
                        proc = Runtime.getRuntime().exec(new String[]{"logcat", "-v", "epoch", "-s", "XCInputService:D"});
                        BufferedReader br = new BufferedReader(new InputStreamReader(proc.getInputStream()));
                        String line;
                        while ((line = br.readLine()) != null) {
                            int kc = 0;
                            if (line.indexOf("KEYCODE_MEDIA_NEXT") >= 0) {
                                kc = KeyEvent.KEYCODE_MEDIA_NEXT;
                            } else if (line.indexOf("KEYCODE_MEDIA_PREVIOUS") >= 0) {
                                kc = KeyEvent.KEYCODE_MEDIA_PREVIOUS;
                            } else if (line.indexOf("KEYCODE_MEDIA_PLAY_PAUSE") >= 0) {
                                kc = KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE;
                            }
                            if (kc == 0) {
                                continue;
                            }
                            long now = System.currentTimeMillis();
                            long lag = 0L;
                            try {
                                String trimmed = line.trim();
                                int sp = trimmed.indexOf(' ');
                                if (sp > 0) {
                                    double epochSec = Double.parseDouble(trimmed.substring(0, sp));
                                    lag = now - (long) (epochSec * 1000.0d);
                                }
                            } catch (Throwable ignored) {
                            }
                            if (lag > 2000L || now - lastInjectMs < 250L) {
                                continue;
                            }
                            lastInjectMs = now;
                            log("keyinject hit " + kc + " lag=" + lag + "ms");
                            if (isMediaCenterFront()) {
                                setMediaKeyReceiver(false, "press media-front");
                                log("keyinject skip(media-front) " + kc);
                                continue;
                            }
                            try {
                                if (sendToOwnSession(kc)) {
                                    setMediaKeyReceiver(true, "press carplay-front");
                                    log("keyinject ok(session) " + kc);
                                } else {
                                    new Instrumentation().sendKeyDownUpSync(kc);
                                    log("keyinject ok(global) " + kc);
                                }
                            } catch (Throwable ex) {
                                log("keyinject EX " + ex);
                            }
                        }
                    } catch (Throwable ex) {
                        log("keyloop EX " + ex);
                    } finally {
                        if (proc != null) {
                            try {
                                proc.destroy();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    round++;
                    log("keyloop restart round=" + round);
                    try {
                        Thread.sleep(2000L);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }, "e03-key-inject").start();
    }

    private static void registerEcarxKeyRx() {
        try {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("ecarx.intent.action.ECARX_KEY_SRC_EVENT");
            intentFilter.addAction("ecarx.intent.action.ECARX_KEY_RSRC_EVENT");
            intentFilter.addAction("ecarx.intent.action.ECARX_KEY_EVENT_MODE_EVENT");
            intentFilter.addAction("android.intent.action.MEDIA_BUTTON");
            intentFilter.setPriority(1000);
            appCtx.registerReceiver(new BroadcastReceiver() { // from class: com.e03.bridge.DimBridge.6
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    int iIntValue;
                    try {
                        StringBuilder sb = new StringBuilder("ecarxKey act=" + intent.getAction());
                        Bundle extras = intent.getExtras();
                        if (extras != null) {
                            for (String str : extras.keySet()) {
                                Object obj = extras.get(str);
                                sb.append(' ');
                                sb.append(str);
                                sb.append('=');
                                sb.append(String.valueOf(obj));
                            }
                        }
                        DimBridge.log(sb.toString());
                        if (extras != null) {
                            String[] strArr = {"keyCode", "key_code", "code", "key"};
                            int length = strArr.length;
                            int i = DimBridge.MEDIA_PLAY_STATE_PAUSE;
                            while (true) {
                                if (i < length) {
                                    String str2 = strArr[i];
                                    if (extras.containsKey(str2)) {
                                        Object obj2 = extras.get(str2);
                                        if (obj2 instanceof Integer) {
                                            iIntValue = ((Integer) obj2).intValue();
                                            break;
                                        }
                                    }
                                    i++;
                                } else {
                                    iIntValue = Integer.MIN_VALUE;
                                    break;
                                }
                            }
                        } else {
                            iIntValue = Integer.MIN_VALUE;
                            break;
                        }
                        if (iIntValue == Integer.MIN_VALUE) {
                            KeyEvent keyEvent = (KeyEvent) intent.getParcelableExtra("android.intent.extra.KEY_EVENT");
                            if (keyEvent == null) {
                                keyEvent = (KeyEvent) intent.getParcelableExtra("event");
                            }
                            if (keyEvent == null) {
                                DimBridge.log("ecarxKey no keycode");
                                return;
                            }
                            DimBridge.log("ecarxKey ke action=" + keyEvent.getAction() + " kc=" + keyEvent.getKeyCode());
                            if (keyEvent.getAction() == 0) {
                                DimBridge.forwardKeyCode(keyEvent.getKeyCode());
                                return;
                            }
                            return;
                        }
                        DimBridge.log("ecarxKey raw=" + iIntValue);
                        if (iIntValue > 0) {
                            DimBridge.forwardKeyCode(iIntValue);
                        }
                    } catch (Throwable th) {
                        DimBridge.log("ecarxKey EX " + th);
                    }
                }
            }, intentFilter);
            log("ecarxKey receiver ready");
        } catch (Throwable th) {
            log("registerEcarxKeyRx EX " + th);
        }
    }

    private static void bindKeyService() {
        try {
            Intent intent = new Intent();
            intent.setClassName(KEY_SVC_PKG, KEY_SVC_CLS);
            log("keysvc bind -> " + appCtx.bindService(intent, new KeyConn(), 1));
        } catch (Throwable th) {
            log("keysvc bind EX " + th);
        }
    }

    private static final class KeyConn implements ServiceConnection {
        private KeyConn() {
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            DimBridge.log("keysvc connected " + componentName);
            for (int i = 200082; i <= 200095; i++) {
                DimBridge.registerKeyCode(iBinder, i);
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            DimBridge.log("keysvc disconnected");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void registerKeyCode(IBinder iBinder, int i) {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(KEY_IFACE);
            parcelObtain.writeInt(i);
            parcelObtain.writeStrongBinder(new KeyCb(i));
            parcelObtain.writeString(appCtx == null ? "com.shihab.diplay.lynk" : appCtx.getPackageName());
            iBinder.transact(ARROW_TURN_BACK_R, parcelObtain, parcelObtain2, MEDIA_PLAY_STATE_PAUSE);
            parcelObtain2.readException();
            log("keysvc register " + i + " -> " + (parcelObtain2.readInt() != 0));
        } catch (Throwable th) {
            try {
                log("keysvc register " + i + " EX " + th);
            } finally {
                parcelObtain2.recycle();
                parcelObtain.recycle();
            }
        }
    }

    private static final class KeyCb extends Binder {
        private final int myCode;

        KeyCb(int i) {
            this.myCode = i;
        }

        @Override // android.os.Binder
        protected boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i == 1) {
                try {
                    parcel.enforceInterface("ecarx.xsf.inputservice.KeyCodeStatusCallBack");
                    int i3 = parcel.readInt();
                    int i4 = parcel.readInt();
                    DimBridge.log("keycb raw=" + i3 + " down=" + i4 + " (reg=" + this.myCode + ")");
                    if (i4 == 1) {
                        DimBridge.forwardKeyCode(i3);
                    }
                } catch (Throwable th) {
                    DimBridge.log("keycb EX " + th);
                }
                return true;
            }
            try {
                return super.onTransact(i, parcel, parcel2, i2);
            } catch (Throwable th2) {
                return false;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void forwardKeyCode(int i) {
        int i2;
        if (i > 0 && i < 1000) {
            forwardKey(new KeyEvent(MEDIA_PLAY_STATE_PAUSE, i));
            return;
        }
        switch (i) {
            case 200082:
                i2 = 88;
                break;
            case 200083:
            case 200084:
            case 200088:
            default:
                log("keycb unmapped raw=" + i);
                return;
            case 200085:
                i2 = 85;
                break;
            case 200086:
                i2 = 126;
                break;
            case 200087:
                i2 = 87;
                break;
            case 200089:
                i2 = 127;
                break;
        }
        forwardKey(new KeyEvent(MEDIA_PLAY_STATE_PAUSE, i2));
    }

    public static void wheelSeen(int i, int i2) {
        log("winKey kc=" + i + " act=" + i2);
        if (i2 == 0) {
            forwardKeyCode(i);
        }
    }

    private static final class PkgCtx extends ContextWrapper {
        PkgCtx(Context context) {
            super(context);
        }

        @Override // android.content.ContextWrapper, android.content.Context
        public String getPackageName() {
            return DimBridge.KEY_SVC_PKG;
        }

        @Override // android.content.ContextWrapper, android.content.Context
        public Context getApplicationContext() {
            return this;
        }
    }

    private static void bindHardKey() {
        try {
            Class<?> cls = Class.forName("com.ecarx.xui.adaptapi.input.Input");
            Object objInvoke = cls.getMethod("create", Context.class).invoke(null, new PkgCtx(appCtx));
            log("hardkey input=" + objInvoke);
            Class<?> cls2 = Class.forName("com.ecarx.xui.adaptapi.input.IKeyCallback");
            Object objInvoke2 = cls.getMethod("requestKeysInterception", int[].class, cls2).invoke(objInvoke, new int[]{200082, 200085, 200087, 200088, 200164}, Proxy.newProxyInstance(cls2.getClassLoader(), new Class[]{cls2}, new KeyInvHandler()));
            StringBuilder sb = new StringBuilder();
            sb.append("hardkey request -> ");
            sb.append(objInvoke2 instanceof int[] ? Arrays.toString((int[]) objInvoke2) : String.valueOf(objInvoke2));
            log(sb.toString());
            try {
                Class<?> cls3 = Class.forName("ecarx.car.ECarXCarHardKeyManager");
                Field declaredField = cls3.getDeclaredField("ECARX_HARD_KEY_MAP");
                declaredField.setAccessible(true);
                log("hardkey whitelist = " + declaredField.get(null));
                Field declaredField2 = Class.forName("com.ecarx.xui.adaptapi.input.Inputimpl").getDeclaredField("mHarKeyManager");
                declaredField2.setAccessible(true);
                Object obj = declaredField2.get(objInvoke);
                String[] strArr = {"mHardKeyService", "mHardKeyList", "mCarInputListenerBound", "mCookie"};
                int length = strArr.length;
                for (int i = MEDIA_PLAY_STATE_PAUSE; i < length; i++) {
                    String str = strArr[i];
                    try {
                        Field declaredField3 = cls3.getDeclaredField(str);
                        declaredField3.setAccessible(true);
                        log("hardkey mgr." + str + " = " + declaredField3.get(obj));
                    } catch (Throwable th) {
                        log("hardkey mgr." + str + " EX " + th);
                    }
                }
            } catch (Throwable th2) {
                log("hardkey whitelist EX " + th2);
            }
        } catch (Throwable th3) {
            log("hardkey EX " + th3);
        }
    }

    private static final class KeyInvHandler implements InvocationHandler {
        private KeyInvHandler() {
        }

        @Override // java.lang.reflect.InvocationHandler
        public Object invoke(Object obj, Method method, Object[] objArr) {
            String name = method.getName();
            if ("onKeyPressed".equals(name) && objArr != null && objArr.length == 1) {
                int iIntValue = ((Integer) objArr[DimBridge.MEDIA_PLAY_STATE_PAUSE]).intValue();
                DimBridge.log("hardkey raw=" + iIntValue);
                DimBridge.forwardKeyCode(iIntValue);
                return Boolean.TRUE;
            }
            if ("equals".equals(name)) {
                return Boolean.valueOf(obj == objArr[0]);
            }
            if ("hashCode".equals(name)) {
                return Integer.valueOf(System.identityHashCode(obj));
            }
            if ("toString".equals(name)) {
                return "E03KeyCallback";
            }
            return null;
        }
    }

    private static void registerMediaButton() {
        try {
            appCtx.registerReceiver(new BroadcastReceiver() { // from class: com.e03.bridge.DimBridge.7
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    try {
                        KeyEvent keyEvent = (KeyEvent) intent.getParcelableExtra("android.intent.extra.KEY_EVENT");
                        if (keyEvent == null) {
                            return;
                        }
                        DimBridge.log("mediabtn kc=" + keyEvent.getKeyCode() + " act=" + keyEvent.getAction());
                        if (keyEvent.getAction() == 0) {
                            DimBridge.forwardKey(keyEvent);
                        }
                    } catch (Throwable th) {
                        DimBridge.log("mediabtn EX " + th);
                    }
                }
            }, new IntentFilter("android.intent.action.MEDIA_BUTTON"));
            log("media button receiver ready");
        } catch (Throwable th) {
            log("registerMediaButton EX " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void forwardKey(KeyEvent keyEvent) {
        try {
            Class<?> cls = Class.forName("com.shilapi.xcertplay.CarPlayMediaKeys");
            Field declaredField = cls.getDeclaredField("INSTANCE");
            declaredField.setAccessible(true);
            log("forwardKey kc=" + keyEvent.getKeyCode() + " -> " + cls.getMethod("dispatchForegroundKey", KeyEvent.class).invoke(declaredField.get(null), keyEvent));
        } catch (Throwable th) {
            log("forwardKey EX " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void bindDim() {
        if (binding || naviIface != null || appCtx == null) {
            return;
        }
        try {
            binding = true;
            Intent intent = new Intent();
            intent.setClassName(PKG_DIM, CLS_DI_SERVER);
            intent.putExtra("app_type", "com.ecarx.di_server");
            log("bindService -> " + appCtx.bindService(intent, new Conn(), 1));
        } catch (Throwable th) {
            binding = false;
            log("bind EX " + th);
        }
    }

    private static final class Conn implements ServiceConnection {
        private Conn() {
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            try {
                Object objInvoke = Class.forName(DimBridge.CLS_ADAPTER_STUB).getMethod("asInterface", IBinder.class).invoke(null, iBinder);
                Object unused = DimBridge.adapterIface = objInvoke;
                Object unused2 = DimBridge.naviIface = objInvoke.getClass().getMethod("getINavigationDI", new Class[DimBridge.MEDIA_PLAY_STATE_PAUSE]).invoke(objInvoke, new Object[DimBridge.MEDIA_PLAY_STATE_PAUSE]);
                String unused3 = DimBridge.lastNavKey = null;
                long unused4 = DimBridge.lastNavPushMs = 0L;
                int unused5 = DimBridge.navOffTicks = DimBridge.MEDIA_PLAY_STATE_PAUSE;
                DimBridge.log("DIM connected, navi=" + DimBridge.naviIface);
                try {
                    Object unused6 = DimBridge.mediaIface = objInvoke.getClass().getMethod("getIMediaDI", new Class[DimBridge.MEDIA_PLAY_STATE_PAUSE]).invoke(objInvoke, new Object[DimBridge.MEDIA_PLAY_STATE_PAUSE]);
                    DimBridge.log("DIM media iface=" + DimBridge.mediaIface);
                } catch (Throwable th) {
                    DimBridge.log("getIMediaDI EX " + th);
                }
                if (DimBridge.turnCls == null) {
                    Class unused7 = DimBridge.turnCls = Class.forName(DimBridge.CLS_TURN);
                    Class unused8 = DimBridge.naviCls = Class.forName(DimBridge.CLS_NAVI);
                    try {
                        Class unused9 = DimBridge.mediaCls = Class.forName(DimBridge.CLS_MEDIA);
                        Class unused10 = DimBridge.mediaICls = Class.forName(DimBridge.CLS_MEDIA_I);
                    } catch (Throwable th2) {
                        DimBridge.log("media class EX " + th2);
                    }
                }
            } catch (Throwable th3) {
                try {
                    DimBridge.log("onServiceConnected EX " + th3);
                } finally {
                    boolean unused11 = DimBridge.binding = false;
                }
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            Object unused = DimBridge.naviIface = null;
            Object unused2 = DimBridge.mediaIface = null;
            boolean unused3 = DimBridge.binding = false;
            DimBridge.log("DIM disconnected, will rebind");
            DimBridge.bindDim();
        }
    }

    private static void loadConsts(Class<?> cls, Map<String, Integer> map, String str) {
        try {
            StringBuilder sb = new StringBuilder();
            Field[] declaredFields = cls.getDeclaredFields();
            int length = declaredFields.length;
            for (int i = MEDIA_PLAY_STATE_PAUSE; i < length; i++) {
                Field field = declaredFields[i];
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == Integer.TYPE) {
                    try {
                        field.setAccessible(true);
                        int i2 = field.getInt(null);
                        map.put(field.getName(), Integer.valueOf(i2));
                        if (field.getName().toUpperCase().contains(str)) {
                            sb.append(field.getName());
                            sb.append('=');
                            sb.append(i2);
                            sb.append(' ');
                        }
                    } catch (Throwable th) {
                    }
                }
            }
            log(cls.getSimpleName() + " consts[" + str + "]: " + ((Object) sb));
        } catch (Throwable th2) {
            log("loadConsts EX " + th2);
        }
    }

    private static int constByName(Map<String, Integer> map, String... strArr) {
        int length = strArr.length;
        for (int i = MEDIA_PLAY_STATE_PAUSE; i < length; i++) {
            Integer num = map.get(strArr[i]);
            if (num != null) {
                return num.intValue();
            }
        }
        return MEDIA_PLAY_STATE_PAUSE;
    }

    private static int constLike(Map<String, Integer> map, int i, String... strArr) {
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            String upperCase = entry.getKey().toUpperCase();
            int length = strArr.length;
            boolean z = false;
            int i2 = MEDIA_PLAY_STATE_PAUSE;
            while (true) {
                if (i2 >= length) {
                    z = true;
                    break;
                }
                if (!upperCase.contains(strArr[i2].toUpperCase())) {
                    break;
                }
                i2++;
            }
            if (z) {
                return entry.getValue().intValue();
            }
        }
        return i;
    }

    private static void startLoop() {
        if (loopStarted) {
            return;
        }
        loopStarted = true;
        Thread thread = new Thread(new Runnable() { // from class: com.e03.bridge.DimBridge.8
            /* JADX INFO: Infinite loop detected, blocks: 25, insns: 0 */
            @Override // java.lang.Runnable
            public void run() {
                DimBridge.log("poll loop start");
                while (true) {
                    try {
                        Thread.sleep(DimBridge.POLL_MS);
                        if (DimBridge.naviIface == null) {
                            if (!DimBridge.binding) {
                                DimBridge.bindDim();
                            }
                        } else {
                            DimBridge.pollNavigation();
                            DimBridge.pollMedia();
                        }
                    } catch (Throwable th) {
                        DimBridge.log("loop EX " + th);
                        try {
                            Thread.sleep(2000L);
                        } catch (Throwable th2) {
                        }
                    }
                }
            }
        }, "e03-dim-poll");
        thread.setDaemon(true);
        thread.start();
    }

    private static Object glanceInstance() {
        try {
            return Class.forName(CLS_GLANCE).getField("INSTANCE").get(null);
        } catch (Throwable th) {
            return null;
        }
    }

    private static Object call(Object obj, String str) {
        try {
            return obj.getClass().getMethod(str, new Class[MEDIA_PLAY_STATE_PAUSE]).invoke(obj, new Object[MEDIA_PLAY_STATE_PAUSE]);
        } catch (Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pollNavigation() {
        Object objGlanceInstance;
        Object objInvoke;
        try {
            if (sweeping || (objGlanceInstance = glanceInstance()) == null || (objInvoke = objGlanceInstance.getClass().getMethod("snapshot", new Class[MEDIA_PLAY_STATE_PAUSE]).invoke(objGlanceInstance, new Object[MEDIA_PLAY_STATE_PAUSE])) == null) {
                return;
            }
            Boolean bool = (Boolean) call(objInvoke, "getConnected");
            Integer num = (Integer) call(objInvoke, "getManeuverType");
            Integer num2 = (Integer) call(objInvoke, "getDrivingSide");
            Integer num3 = (Integer) call(objInvoke, "getDistanceMeters");
            String str = (String) call(objInvoke, "getRoad");
            Long l = (Long) call(objInvoke, "getRemainingMeters");
            Long l2 = (Long) call(objInvoke, "getRemainingSeconds");
            if (bool == null || !bool.booleanValue() || num == null || num.intValue() <= 0) {
                navOffTicks++;
                if (lastNavOn && navOffTicks >= ARROW_TURN_L_T) {
                    lastNavOn = false;
                    lastNavKey = null;
                    sendEnd();
                    return;
                }
                return;
            }
            navOffTicks = MEDIA_PLAY_STATE_PAUSE;
            lastNavOn = true;
            StringBuilder sb = new StringBuilder();
            sb.append(num);
            sb.append("|");
            sb.append(num3);
            sb.append("|");
            sb.append(str == null ? "" : str);
            sb.append("|");
            sb.append(l);
            sb.append("|");
            sb.append(l2);
            String string = sb.toString();
            boolean z = !string.equals(lastNavKey);
            lastNavKey = string;
            lastNavPushMs = System.currentTimeMillis();
            boolean z2 = z || System.currentTimeMillis() - lastNavLogMs > 8000;
            if (z2) {
                lastNavLogMs = System.currentTimeMillis();
            }
            sendTurn(num.intValue(), num2 == null ? MEDIA_PLAY_STATE_PAUSE : num2.intValue(), num3 == null ? MEDIA_PLAY_STATE_PAUSE : num3.intValue(), str, l, l2, z2);
        } catch (Throwable th) {
            log("pollNavigation EX " + th);
        }
    }

    private static void sendTurn(int i, int i2, int i3, String str, Long l, Long l2, boolean z) {
        try {
            if (naviIface != null && turnCls != null) {
                Object objNewInstance = turnCls.newInstance();
                int iMapArrow = mapArrow(i, i2, str);
                lastNavValid = true;
                lastNavType = i;
                lastNavSide = i2;
                lastNavDist = i3;
                lastNavRoad = str;
                lastNavRemainM = l;
                lastNavRemainS = l2;
                lastNavPushMs = System.currentTimeMillis();
                if (z) {
                    log("navi push type=" + i + " side=" + i2 + " arrow=0x" + Integer.toHexString(iMapArrow) + " dist=" + i3 + " road=" + str + " remain=" + l + " left=" + l2);
                }
                setTurn(objNewInstance, "setTurnState", Integer.TYPE, 1);
                setTurn(objNewInstance, "setArrow2", Integer.TYPE, Integer.valueOf(iMapArrow));
                setTurn(objNewInstance, "setNavigationIcon1", Short.TYPE, (short) 0);
                setTurn(objNewInstance, "setDistanceIcon4", Short.TYPE, (short) 0);
                setTurn(objNewInstance, "setTimeIcon6", Short.TYPE, (short) 0);
                if (str != null && str.length() > 0) {
                    setTurn(objNewInstance, "setStreetName3", String.class, str);
                }
                setTurn(objNewInstance, "setDistance5", String.class, String.valueOf(l != null ? l.longValue() : i3));
                if (l2 != null) {
                    setTurn(objNewInstance, "setTimeEstimated7", String.class, String.valueOf(l2.longValue()));
                }
                setTurn(objNewInstance, "setNameOfSource8", String.class, "CarPlay");
                setTurn(objNewInstance, "setDistanceToNextGuidance9", String.class, String.valueOf(i3));
                (naviCls != null ? naviCls : Class.forName(CLS_NAVI)).getMethod("turnByTurn", turnCls).invoke(naviIface, objNewInstance);
            }
        } catch (Throwable th) {
            log("sendTurn EX " + th);
        }
    }

    private static void repushNavigation(String str) {
        if (!lastNavValid || sweeping || System.currentTimeMillis() - lastNavPushMs < POLL_MS) {
            return;
        }
        log("navi repush (" + str + ")");
        sendTurn(lastNavType, lastNavSide, lastNavDist, lastNavRoad, lastNavRemainM, lastNavRemainS, false);
    }

    private static void sendEnd() {
        lastNavValid = false;
        try {
            if (naviIface != null && turnCls != null) {
                Object objNewInstance = turnCls.newInstance();
                setTurn(objNewInstance, "setTurnState", Integer.TYPE, Integer.valueOf(ARROW_TURN_BACK_R));
                (naviCls != null ? naviCls : Class.forName(CLS_NAVI)).getMethod("turnByTurn", turnCls).invoke(naviIface, objNewInstance);
                log("nav end sent");
            }
        } catch (Throwable th) {
            log("sendEnd EX " + th);
        }
    }

    private static int mapArrow(int i, int i2, String str) {
        Integer numArrowOverride = arrowOverride(i);
        if (numArrowOverride != null) {
            return numArrowOverride.intValue();
        }
        if (str != null && str.length() > 0) {
            if (str.contains("收费站") || str.contains("收费处")) {
                return ARROW_W_TOLL;
            }
            if (str.contains("隧道")) {
                return ARROW_W_TUNNEL;
            }
            if (str.contains("停车场") || str.contains("停车楼") || str.contains("地下车库")) {
                return ARROW_W_PARK;
            }
            if (str.contains("靠左") || str.contains("靠右")) {
                return ARROW_W_FORK;
            }
        }
        return semanticToWhite(toSemantic(i, i2));
    }

    private static int toSemantic(int i, int i2) {
        boolean z = i2 == 1;
        if (i < ARROW_LEFT_SIDE || i >= 47) {
            switch (i) {
                case 1:
                    return 1;
                case ARROW_TURN_BACK_L /* 2 */:
                    return ARROW_TURN_BACK_L;
                case ARROW_TURN_BACK_R /* 3 */:
                    return 11;
                case ARROW_TURN_R_T /* 4 */:
                    if (z) {
                        return 10;
                    }
                    return ARROW_TURN_L_D;
                case ARROW_TURN_L_T /* 5 */:
                    return 11;
                case 6:
                    return AP_ENABLED;
                case ARROW_TURN_L /* 7 */:
                    return 24;
                case ARROW_TURN_R_D /* 8 */:
                    return 11;
                case ARROW_TURN_L_D /* 9 */:
                    return 11;
                case 10:
                    return 48;
                case 11:
                    return 11;
                case AP_ENABLING /* 12 */:
                    return 48;
                case AP_ENABLED /* 13 */:
                    return ARROW_TURN_BACK_R;
                case 14:
                    return ARROW_TURN_R_T;
                default:
                    switch (i) {
                        case 18:
                        case 19:
                        case 26:
                            if (z) {
                                return 10;
                            }
                            return ARROW_TURN_L_D;
                        case 20:
                            return 1;
                        case 21:
                            return ARROW_TURN_BACK_L;
                        case 22:
                            return ARROW_TURN_BACK_R;
                        case 23:
                            return ARROW_TURN_R_T;
                        case 24:
                        case 25:
                        case ARROW_RIGHT_SIDE /* 27 */:
                            return 48;
                        default:
                            switch (i) {
                                case 47:
                                    return ARROW_TURN_L;
                                case 48:
                                    return ARROW_TURN_R_D;
                                case 49:
                                    return ARROW_TURN_BACK_R;
                                case 50:
                                    return ARROW_TURN_R_T;
                                case 51:
                                    return 11;
                                case 52:
                                    return ARROW_TURN_BACK_R;
                                case 53:
                                    return ARROW_TURN_R_T;
                                default:
                                    return 11;
                            }
                    }
            }
        }
        if (i - 27 > 10) {
            return AP_ENABLED;
        }
        return z ? i + ARROW_TURN_L : i - ARROW_TURN_BACK_R;
    }

    private static int semanticToWhite(int i) {
        if (i == 1) {
            return ARROW_W_L90;
        }
        if (i == ARROW_TURN_BACK_L) {
            return ARROW_W_R90;
        }
        if (i == ARROW_TURN_BACK_R) {
            return ARROW_W_SL;
        }
        if (i == ARROW_TURN_R_T) {
            return ARROW_W_SR;
        }
        if (i == AP_ENABLED) {
            return ARROW_W_ROUND;
        }
        if (i != 48) {
            switch (i) {
                case ARROW_TURN_L /* 7 */:
                    return ARROW_W_L_SHARP;
                case ARROW_TURN_R_D /* 8 */:
                    return ARROW_W_R_SHARP;
                case ARROW_TURN_L_D /* 9 */:
                    return ARROW_W_U_L;
                case 10:
                    return ARROW_W_U_R;
                case 11:
                    return ARROW_W_STRAIGHT;
                default:
                    if (i >= 24 && i <= 43) {
                        int i2 = i <= 33 ? i - 23 : i - 33;
                        if (i2 >= 1 && i2 <= 10) {
                            return i2 + ARROW_W_EXIT_BASE;
                        }
                    }
                    return ARROW_W_STRAIGHT;
            }
        }
        return ARROW_W_DEST;
    }

    private static void setTurn(Object obj, String str, Class<?> cls, Object obj2) {
        try {
            turnCls.getMethod(str, cls).invoke(obj, obj2);
        } catch (Throwable th) {
            log("turn setter failed " + str + " " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pollMedia() {
        Boolean bool;
        Object objCall;
        try {
            if (mediaIface != null && mediaCls != null) {
                Object objCurrentNowPlaying = currentNowPlaying();
                if (objCurrentNowPlaying != null) {
                    npSeen = true;
                }
                Long l = null;
                String str = objCurrentNowPlaying == null ? null : str(objCurrentNowPlaying, "getTitle");
                String str2 = objCurrentNowPlaying == null ? null : str(objCurrentNowPlaying, "getArtist");
                String str3 = objCurrentNowPlaying == null ? null : str(objCurrentNowPlaying, "getAlbum");
                Long lNum = objCurrentNowPlaying == null ? null : num(objCurrentNowPlaying, "getDurationMillis");
                Long lNum2 = objCurrentNowPlaying == null ? null : num(objCurrentNowPlaying, "getElapsedMillis");
                if (objCurrentNowPlaying == null) {
                    bool = null;
                } else {
                    bool = bool(objCurrentNowPlaying, "getPlaying");
                }
                String str4 = objCurrentNowPlaying == null ? null : str(objCurrentNowPlaying, "getSourceApp");
                String str5 = "";
                if (str == null || str.length() == 0) {
                    Object objGlanceInstance = glanceInstance();
                    if (objGlanceInstance == null) {
                        return;
                    }
                    Field declaredField = objGlanceInstance.getClass().getDeclaredField("song");
                    declaredField.setAccessible(true);
                    Object obj = declaredField.get(null);
                    if (obj == null || (objCall = call(obj, "current")) == null) {
                        return;
                    }
                    str = (String) call(objCall, "getText");
                    String str6 = (String) call(objCall, "getLine");
                    Boolean bool2 = (Boolean) call(objCall, "getPlaying");
                    boolean z = bool2 != null && bool2.booleanValue();
                    if (str == null || str.length() == 0) {
                        str = str6;
                    }
                    if ((str == null || str.length() == 0) && str6 == null) {
                        return;
                    }
                    str2 = splitArtist(str, str6);
                    bool = Boolean.valueOf(z);
                    str4 = null;
                    lNum2 = null;
                    str3 = "";
                } else {
                    l = lNum;
                }
                boolean z2 = bool != null && bool.booleanValue();
                long jLongValue = l == null ? 0L : l.longValue();
                long jLongValue2 = lNum2 == null ? 0L : lNum2.longValue();
                if (jLongValue < 0) {
                    jLongValue = 0;
                }
                if (jLongValue2 < 0) {
                    jLongValue2 = 0;
                }
                if (jLongValue > 0 && jLongValue2 > jLongValue) {
                    jLongValue2 = jLongValue;
                }
                String strCoverSig = coverSig();
                String str7 = str2 + "|" + str3 + "|" + z2 + "|" + jLongValue + "|" + strCoverSig;
                if (!str7.equals(lastMediaKey)) {
                    lastMediaKey = str7;
                    Object objNewInstance = mediaCls.newInstance();
                    int i = z2 ? 1 : MEDIA_PLAY_STATE_PAUSE;
                    if (str != null) {
                        str5 = str;
                    }
                    setMedia(objNewInstance, "setSongTitle10", String.class, str5);
                    setMedia(objNewInstance, "setArtistName11", String.class, str2 == null ? "" : str2);
                    setMedia(objNewInstance, "setAlbumName9", String.class, str3 == null ? "" : str3);
                    if (str4 == null || str4.length() <= 0) {
                        str4 = "CarPlay";
                    }
                    setMedia(objNewInstance, "setCurrentSource8", String.class, str4);
                    setMedia(objNewInstance, "setBaseMediaType", Integer.TYPE, 6);
                    setMedia(objNewInstance, "setBasePlayState", Integer.TYPE, Integer.valueOf(i));
                    setMedia(objNewInstance, "setPlayIcon1", Integer.TYPE, Integer.valueOf(i));
                    setMedia(objNewInstance, "setBaseCurrentTime", Long.TYPE, Long.valueOf(jLongValue2));
                    setMedia(objNewInstance, "setBaseTotalTime", Long.TYPE, Long.valueOf(jLongValue));
                    setMedia(objNewInstance, "setTemplateName18", String.class, "CarPlay");
                    log("media push t=" + brief(str) + " a=" + brief(str2) + " alb=" + brief(str3) + " play=" + z2 + " total=" + jLongValue + " coverNew=" + (lastCoverSig == null || !lastCoverSig.equals(strCoverSig)));
                    applyCover(objNewInstance, true);
                    Class<?> cls = mediaICls != null ? mediaICls : Class.forName(CLS_MEDIA_I);
                    try {
                        cls.getMethod("updateMediaInfo", mediaCls).invoke(mediaIface, objNewInstance);
                        cls.getMethod("updatePlayStatus", mediaCls).invoke(mediaIface, objNewInstance);
                        repushNavigation("after-media");
                    } catch (Throwable th) {
                        log("updateMedia EX " + th);
                    }
                }
                if (jLongValue > 0 || jLongValue2 > 0) {
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    if (jCurrentTimeMillis - lastProgressAt >= 1000 || Math.abs(jLongValue2 - lastProgressMs) >= 3000) {
                        lastProgressAt = jCurrentTimeMillis;
                        lastProgressMs = jLongValue2;
                        try {
                            (mediaICls != null ? mediaICls : Class.forName(CLS_MEDIA_I)).getMethod("updateCurrentProgress", Long.TYPE).invoke(mediaIface, Long.valueOf(jLongValue2));
                        } catch (Throwable th2) {
                            log("updateProgress EX " + th2);
                        }
                        maybeReleaseBtAudio();
                    }
                }
            }
        } catch (NoSuchFieldException e) {
            if (lastMediaKey == null) {
                lastMediaKey = "__nofield__";
                log("song field missing: " + e);
            }
        } catch (Throwable th3) {
            log("pollMedia EX " + th3);
        }
    }

    private static void maybeReleaseBtAudio() {
        if (btReleased) {
            return;
        }
        btReleased = true;
        releaseBtAudio("auto");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void releaseBtAudio(final String str) {
        try {
            BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
            if (defaultAdapter == null) {
                log("bt[" + str + "]: no adapter");
                return;
            }
            log("bt[" + str + "]: adapter enabled=" + defaultAdapter.isEnabled());
            if (!defaultAdapter.isEnabled()) {
                return;
            }
            int[] iArr = {21, 16, 11, 1};
            for (int i = MEDIA_PLAY_STATE_PAUSE; i < iArr.length; i++) {
                int i2 = iArr[i];
                log("bt[" + str + "]: profile proxy requested " + i2 + " ok=" + defaultAdapter.getProfileProxy(appCtx, new BluetoothProfile.ServiceListener() { // from class: com.e03.bridge.DimBridge.9
                    @Override // android.bluetooth.BluetoothProfile.ServiceListener
                    public void onServiceConnected(int i3, BluetoothProfile bluetoothProfile) {
                        try {
                            List<BluetoothDevice> connectedDevices = bluetoothProfile.getConnectedDevices();
                            int size = connectedDevices == null ? DimBridge.MEDIA_PLAY_STATE_PAUSE : connectedDevices.size();
                            DimBridge.log("bt[" + str + "]: profile=" + i3 + " connected=" + size);
                            for (int i4 = DimBridge.MEDIA_PLAY_STATE_PAUSE; i4 < size; i4++) {
                                BluetoothDevice bluetoothDevice = connectedDevices.get(i4);
                                try {
                                    DimBridge.log("bt[" + str + "]: disconnect profile=" + i3 + " dev=" + bluetoothDevice.getAddress() + " ret=" + bluetoothProfile.getClass().getMethod("disconnect", BluetoothDevice.class).invoke(bluetoothProfile, bluetoothDevice));
                                } catch (Throwable th) {
                                    DimBridge.log("bt[" + str + "]: disconnect EX " + th);
                                }
                            }
                        } catch (Throwable th2) {
                            DimBridge.log("bt[" + str + "]: onServiceConnected EX " + th2);
                        }
                    }

                    @Override // android.bluetooth.BluetoothProfile.ServiceListener
                    public void onServiceDisconnected(int i3) {
                    }
                }, i2));
            }
        } catch (Throwable th) {
            log("bt[" + str + "] EX " + th);
        }
    }

    private static Object currentNowPlaying() {
        try {
            Field declaredField = Class.forName("com.shilapi.xcertplay.CarPlayMediaKeys").getDeclaredField("nowPlaying");
            declaredField.setAccessible(true);
            return declaredField.get(null);
        } catch (Throwable th) {
            return null;
        }
    }

    private static String str(Object obj, String str) {
        try {
            Object objInvoke = obj.getClass().getMethod(str, new Class[MEDIA_PLAY_STATE_PAUSE]).invoke(obj, new Object[MEDIA_PLAY_STATE_PAUSE]);
            if (objInvoke == null) {
                return null;
            }
            return String.valueOf(objInvoke);
        } catch (Throwable th) {
            return null;
        }
    }

    private static Long num(Object obj, String str) {
        try {
            Object objInvoke = obj.getClass().getMethod(str, new Class[MEDIA_PLAY_STATE_PAUSE]).invoke(obj, new Object[MEDIA_PLAY_STATE_PAUSE]);
            return objInvoke != null ? Long.valueOf(((Number) objInvoke).longValue()) : null;
        } catch (Throwable th) {
            return null;
        }
    }

    private static Boolean bool(Object obj, String str) {
        try {
            Object objInvoke = obj.getClass().getMethod(str, new Class[MEDIA_PLAY_STATE_PAUSE]).invoke(obj, new Object[MEDIA_PLAY_STATE_PAUSE]);
            if (objInvoke == null) {
                return null;
            }
            return (Boolean) objInvoke;
        } catch (Throwable th) {
            return null;
        }
    }

    private static Object artworkBitmap() {
        try {
            Field declaredField = Class.forName("com.shilapi.xcertplay.CarPlayMediaKeys").getDeclaredField("artwork");
            declaredField.setAccessible(true);
            return declaredField.get(null);
        } catch (Throwable th) {
            return null;
        }
    }

    private static String coverSig() {
        Object objArtworkBitmap = artworkBitmap();
        if (objArtworkBitmap == null) {
            return "none";
        }
        try {
            int iIntValue = ((Integer) objArtworkBitmap.getClass().getMethod("getWidth", new Class[MEDIA_PLAY_STATE_PAUSE]).invoke(objArtworkBitmap, new Object[MEDIA_PLAY_STATE_PAUSE])).intValue();
            int iIntValue2 = ((Integer) objArtworkBitmap.getClass().getMethod("getHeight", new Class[MEDIA_PLAY_STATE_PAUSE]).invoke(objArtworkBitmap, new Object[MEDIA_PLAY_STATE_PAUSE])).intValue();
            StringBuilder sb = new StringBuilder("px:");
            sb.append(iIntValue);
            sb.append('x');
            sb.append(iIntValue2);
            for (int i = MEDIA_PLAY_STATE_PAUSE; i < ARROW_TURN_R_T; i++) {
                for (int i2 = MEDIA_PLAY_STATE_PAUSE; i2 < ARROW_TURN_R_T; i2++) {
                    int iIntValue3 = ((Integer) objArtworkBitmap.getClass().getMethod("getPixel", Integer.TYPE, Integer.TYPE).invoke(objArtworkBitmap, Integer.valueOf((((i2 * ARROW_TURN_BACK_L) + 1) * iIntValue) / ARROW_TURN_R_D), Integer.valueOf((((i * ARROW_TURN_BACK_L) + 1) * iIntValue2) / ARROW_TURN_R_D))).intValue();
                    sb.append(':');
                    sb.append(Integer.toHexString(iIntValue3));
                }
            }
            return sb.toString();
        } catch (Throwable th) {
            return "err";
        }
    }

    private static void applyCover(Object obj, boolean z) {
        try {
            Object objArtworkBitmap = artworkBitmap();
            if (objArtworkBitmap == null) {
                return;
            }
            String strCoverSig = coverSig();
            String str = lastCoverSig;
            boolean z2 = str == null || !lastCoverSig.equals(strCoverSig);
            if (z2) {
                File externalFilesDir = appCtx.getExternalFilesDir(null);
                if (externalFilesDir == null) {
                    log("cover: no external files dir");
                    return;
                }
                File file = new File(externalFilesDir, "cover");
                if (!file.exists() && !file.mkdirs()) {
                    log("cover: mkdirs failed " + file);
                    return;
                }
                File file2 = new File(file, "cp_" + System.currentTimeMillis() + ".jpg");
                FileOutputStream fileOutputStream = new FileOutputStream(file2);
                try {
                    boolean zCompress = ((Bitmap) objArtworkBitmap).compress(Bitmap.CompressFormat.JPEG, 90, fileOutputStream);
                    fileOutputStream.close();
                    if (zCompress && file2.length() != 0) {
                        file2.setReadable(true, false);
                        try {
                            Runtime.getRuntime().exec(new String[]{"chmod", "644", file2.getAbsolutePath()}).waitFor();
                        } catch (Throwable th) {
                        }
                        File[] fileArrListFiles = file.listFiles();
                        if (fileArrListFiles != null && fileArrListFiles.length > ARROW_TURN_BACK_L) {
                            Arrays.sort(fileArrListFiles, new Comparator<File>() { // from class: com.e03.bridge.DimBridge.10
                                @Override // java.util.Comparator
                                public int compare(File file3, File file4) {
                                    return file3.getName().compareTo(file4.getName());
                                }
                            });
                            for (int i = MEDIA_PLAY_STATE_PAUSE; i < fileArrListFiles.length - ARROW_TURN_BACK_L; i++) {
                                if (!fileArrListFiles[i].getName().equals(file2.getName())) {
                                    fileArrListFiles[i].delete();
                                }
                            }
                        }
                        lastCoverSig = strCoverSig;
                        lastCoverPath = file2.getAbsolutePath();
                        lastCoverDir = file.getAbsolutePath();
                        log("cover saved " + lastCoverPath + " (" + file2.length() + "B)");
                    }
                    log("cover: compress failed");
                    return;
                } catch (Throwable th2) {
                    fileOutputStream.close();
                    throw th2;
                }
            }
            if (z && z2 && lastCoverPath != null) {
                setMedia(obj, "setAlbumCover2", Uri.class, Uri.parse("file://" + lastCoverPath));
                log("cover pushed (changed) " + lastCoverPath);
                return;
            }
            if (lastCoverPath != null) {
                setMedia(obj, "setAlbumCover2", Uri.class, Uri.parse("file://" + lastCoverPath));
                log("cover kept (same uri)");
            }
        } catch (Throwable th3) {
            log("applyCover EX " + th3);
        }
    }

    private static String splitArtist(String str, String str2) {
        if (str2 == null) {
            return "";
        }
        int iIndexOf = str2.indexOf(" - ");
        if (iIndexOf > 0) {
            return str2.substring(iIndexOf + ARROW_TURN_BACK_R).trim();
        }
        if (str == null || str.length() <= 0 || !str2.startsWith(str)) {
            return "";
        }
        String strTrim = str2.substring(str.length()).trim();
        if (strTrim.startsWith("-")) {
            return strTrim.substring(1).trim();
        }
        return strTrim;
    }

    private static void setMedia(Object obj, String str, Class<?> cls, Object obj2) {
        try {
            mediaCls.getMethod(str, cls).invoke(obj, obj2);
        } catch (Throwable th) {
            log("media setter missing " + str + " (" + th.getClass().getSimpleName() + ")");
        }
    }

    private static String brief(String str) {
        if (str == null) {
            return "";
        }
        return str.length() > 24 ? str.substring(MEDIA_PLAY_STATE_PAUSE, 24) : str;
    }

    public static void logExternal(String str) {
        log(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        Log.e(TAG, str);
        try {
            if (appCtx != null) {
                FileOutputStream fileOutputStream = new FileOutputStream(new File(appCtx.getFilesDir(), "e03_bridge.log"), true);
                fileOutputStream.write((System.currentTimeMillis() + " " + str + "\n").getBytes("UTF-8"));
                fileOutputStream.close();
            }
        } catch (Throwable th) {
        }
    }

    private static void registerSweep() {
        try {
            BroadcastReceiver broadcastReceiver = new BroadcastReceiver() { // from class: com.e03.bridge.DimBridge.11
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    if ("com.e03.bridge.BT_RELEASE".equals(intent.getAction())) {
                        boolean unused = DimBridge.btReleased = true;
                        DimBridge.releaseBtAudio("manual");
                    } else {
                        if (DimBridge.sweeping) {
                            return;
                        }
                        final int intExtra = intent.getIntExtra("start", DimBridge.ARROW_W_SL);
                        final int intExtra2 = intent.getIntExtra("end", 142);
                        final int iMax = Math.max(1, intent.getIntExtra("step", 1));
                        final int iMax2 = Math.max(600, intent.getIntExtra("delay", 2500));
                        boolean unused2 = DimBridge.sweeping = true;
                        Thread thread = new Thread(new Runnable() { // from class: com.e03.bridge.DimBridge.11.1
                            @Override // java.lang.Runnable
                            public void run() {
                                try {
                                    int i = intExtra;
                                    while (i <= intExtra2) {
                                        DimBridge.sendArrowCode(i);
                                        Thread.sleep(iMax2);
                                        i += iMax;
                                    }
                                } catch (Throwable th) {
                                    try {
                                        DimBridge.log("sweep EX " + th);
                                    } finally {
                                        boolean unused3 = DimBridge.sweeping = false;
                                    }
                                }
                            }
                        }, "e03-sweep");
                        thread.setDaemon(true);
                        thread.start();
                    }
                }
            };
            IntentFilter intentFilter = new IntentFilter("com.e03.bridge.SWEEP");
            intentFilter.addAction("com.e03.bridge.BT_RELEASE");
            appCtx.registerReceiver(broadcastReceiver, intentFilter);
            log("sweep receiver ready");
        } catch (Throwable th) {
            log("registerSweep EX " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void sendArrowCode(int i) {
        try {
            if (naviIface != null && turnCls != null) {
                Object objNewInstance = turnCls.newInstance();
                setTurn(objNewInstance, "setTurnState", Integer.TYPE, 1);
                setTurn(objNewInstance, "setArrow2", Integer.TYPE, Integer.valueOf(i));
                setTurn(objNewInstance, "setStreetName3", String.class, "箭头码 " + i);
                setTurn(objNewInstance, "setDistance5", String.class, "1200");
                setTurn(objNewInstance, "setTimeEstimated7", String.class, "60");
                setTurn(objNewInstance, "setNameOfSource8", String.class, "CarPlayTest");
                setTurn(objNewInstance, "setDistanceToNextGuidance9", String.class, "300");
                (naviCls != null ? naviCls : Class.forName(CLS_NAVI)).getMethod("turnByTurn", turnCls).invoke(naviIface, objNewInstance);
                log("sweep arrow=" + i);
            }
        } catch (Throwable th) {
            log("sendArrowCode EX " + th);
        }
    }

    private static Integer arrowOverride(int i) {
        try {
            SharedPreferences sharedPreferences = appCtx.getSharedPreferences("e03_bridge", MEDIA_PLAY_STATE_PAUSE);
            int i2 = sharedPreferences.getInt("arrow_" + i, -1);
            if (i2 < 0) {
                i2 = sharedPreferences.getInt("arrow_all", -1);
            }
            if (i2 < 0) {
                return null;
            }
            return Integer.valueOf(i2);
        } catch (Throwable th) {
            return null;
        }
    }

    private static void startHotspotLater() {
        Thread thread = new Thread(new Runnable() { // from class: com.e03.bridge.DimBridge.12
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Thread.sleep(3000L);
                } catch (Throwable th) {
                }
                for (int i = DimBridge.MEDIA_PLAY_STATE_PAUSE; i < 20; i++) {
                    int iApState = DimBridge.apState();
                    if (iApState == DimBridge.AP_ENABLED || iApState == DimBridge.AP_ENABLING) {
                        DimBridge.log("hotspot: open() before state=" + iApState + " already enabled, skip");
                        return;
                    }
                    if (DimBridge.openHotspotOnce("try" + i)) {
                        DimBridge.watchHotspot();
                        return;
                    }
                    try {
                        Thread.sleep(3000L);
                    } catch (Throwable th2) {
                    }
                }
                DimBridge.log("hotspot: give up, state=" + DimBridge.apState());
            }
        }, "e03-hotspot");
        thread.setDaemon(true);
        thread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void watchHotspot() {
        Thread thread = new Thread(new Runnable() { // from class: com.e03.bridge.DimBridge.13
            @Override // java.lang.Runnable
            public void run() {
                for (int i = DimBridge.MEDIA_PLAY_STATE_PAUSE; i < DimBridge.AP_ENABLING; i++) {
                    try {
                        Thread.sleep(15000L);
                    } catch (Throwable th) {
                    }
                    try {
                        int iApState = DimBridge.apState();
                        if (iApState != DimBridge.AP_ENABLED && iApState != DimBridge.AP_ENABLING) {
                            DimBridge.log("hotspot: dropped to " + iApState + ", reopen");
                            StringBuilder sb = new StringBuilder();
                            sb.append("watch");
                            sb.append(i);
                            DimBridge.openHotspotOnce(sb.toString());
                        }
                    } catch (Throwable th2) {
                        DimBridge.log("hotspot: watch EX " + th2);
                    }
                }
                DimBridge.log("hotspot: watch end, state=" + DimBridge.apState());
            }
        }, "e03-hotspot-watch");
        thread.setDaemon(true);
        thread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean openHotspotOnce(String str) {
        try {
            if (appCtx == null) {
                return false;
            }
            WifiManager wifiManager = (WifiManager) appCtx.getSystemService("wifi");
            if (wifiManager == null) {
                log("hotspot[" + str + "]: no WifiManager");
                return false;
            }
            log("hotspot[" + str + "]: open() before state=" + apState());
            try {
                if (!wifiManager.isWifiEnabled()) {
                    log("hotspot[" + str + "]: wifi off, enable first");
                    wifiManager.setWifiEnabled(true);
                    Thread.sleep(3000L);
                }
                log("hotspot[" + str + "]: wifiEnabled=" + wifiManager.isWifiEnabled());
            } catch (Throwable th) {
                log("hotspot[" + str + "]: wifi toggle EX " + th);
            }
            Class<?> cls = Class.forName("android.net.wifi.WifiConfiguration");
            Object objInvoke = null;
            try {
                objInvoke = WifiManager.class.getMethod("getWifiApConfiguration", new Class[MEDIA_PLAY_STATE_PAUSE]).invoke(wifiManager, new Object[MEDIA_PLAY_STATE_PAUSE]);
                String strValueOf = "null";
                if (objInvoke != null) {
                    strValueOf = String.valueOf(cls.getField("SSID").get(objInvoke));
                }
                log("hotspot[" + str + "]: apConfig=" + strValueOf);
            } catch (Throwable th2) {
                log("hotspot[" + str + "]: getWifiApConfiguration EX " + th2);
            }
            Object objInvoke2 = WifiManager.class.getMethod("startSoftAp", cls).invoke(wifiManager, objInvoke);
            int iApState = apState();
            log("hotspot[" + str + "]: startSoftAp ret=" + objInvoke2 + " after=" + iApState);
            if (iApState != AP_ENABLED && iApState != AP_ENABLING) {
                if (Boolean.TRUE.equals(objInvoke2)) {
                    confirmApAsync();
                    return true;
                }
            }
            return true;
        } catch (Throwable th3) {
            log("hotspot[" + str + "]: startSoftAp EX " + th3 + " cause=" + th3.getCause());
        }
        return false;
    }

    private static void confirmApAsync() {
        Thread thread = new Thread(new Runnable() { // from class: com.e03.bridge.DimBridge.14
            @Override // java.lang.Runnable
            public void run() {
                for (int i = 1; i <= 20; i++) {
                    try {
                        Thread.sleep(1000L);
                    } catch (Throwable th) {
                    }
                    int iApState = DimBridge.apState();
                    if (iApState == DimBridge.AP_ENABLED || iApState == DimBridge.AP_ENABLING) {
                        DimBridge.log("hotspot: ap confirmed after " + i + "s, state=" + iApState);
                        return;
                    }
                }
                DimBridge.log("hotspot: ap still " + DimBridge.apState() + " after 20s (startSoftAp ret=true)");
            }
        }, "e03-hotspot-confirm");
        thread.setDaemon(true);
        thread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int apState() {
        try {
            Object objInvoke = WifiManager.class.getMethod("getWifiApState", new Class[MEDIA_PLAY_STATE_PAUSE]).invoke((WifiManager) appCtx.getSystemService("wifi"), new Object[MEDIA_PLAY_STATE_PAUSE]);
            return objInvoke != null ? ((Integer) objInvoke).intValue() : -1;
        } catch (Throwable th) {
            return -1;
        }
    }

    private static void setField(Class<?> cls, Object obj, String str, Object obj2) {
        try {
            cls.getField(str).set(obj, obj2);
        } catch (Throwable th) {
            try {
                Field declaredField = cls.getDeclaredField(str);
                declaredField.setAccessible(true);
                declaredField.set(obj, obj2);
            } catch (Throwable th2) {
                log("setField fail " + str + " " + th2);
            }
        }
    }
}
