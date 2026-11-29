package oximeter.ramLabs.namespace;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.support.multidex.MultiDex;

import com.google.android.gms.analytics.GoogleAnalytics;
import com.google.android.gms.analytics.Tracker;
import com.karumi.dexter.Dexter;

import java.io.File;
import java.util.Calendar;

import common.ramlabs.namespace.utils.AndroidUtils;
import common.ramlabs.namespace.utils.Log;
import common.ramlabs.namespace.utils.Metrics;

public class OximeterApp extends Application {
    public static Context AppContext = null;
    public static SharedPreferences AppSharedPrefs = null;
    private static OximeterApp _thisApplication;
    private static long startupMillis = 0;
    public static final String LOGS_LOCATION = (new File(Environment.getExternalStorageDirectory(), Consts.FOLDER)).getAbsolutePath();


    public static OximeterApp getApplication() {
        return _thisApplication;
    }

    public static long getStartupMillis ()
    {
        return startupMillis;
    }

    private Tracker mTracker;

    @Override
    public void onCreate() {
        super.onCreate();

        _thisApplication = this;
        startupMillis = Calendar.getInstance().getTimeInMillis();

        // Initialize requiered WorldSummits engines
        AppContext = getApplicationContext();
        AppSharedPrefs = PreferenceManager.getDefaultSharedPreferences(AppContext);

        Metrics.LOG_TAG = Consts.LOG_TAG;

        // Initialize the singletons so their instances
        // are bound to the application process.

        Log.Prepare(LOGS_LOCATION);
        Log.i("Oximeter Starting!!");

        initDexter();
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        Log.i("Oximeter Stopping!!");
    }

    private void initDexter() {
        if (AndroidUtils.mustCheckPermissions())
            Dexter.initialize(this);
    }

    /**
     * Gets the default {@link Tracker} for this {@link Application}.
     *
     * @return tracker
     */
    synchronized public Tracker getDefaultTracker() {
        if (mTracker == null) {
            GoogleAnalytics analytics = GoogleAnalytics.getInstance(this);
            // To enable debug logging use: adb shell setprop log.tag.GAv4 DEBUG
            mTracker = analytics.newTracker(R.xml.global_tracker);
        }
        return mTracker;
    }
}