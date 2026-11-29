package oximeter.ramLabs.namespace.presenters;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.location.Location;
import android.os.Environment;
import android.os.Handler;
import android.os.SystemClock;

import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.single.PermissionListener;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;

import common.ramlabs.namespace.base.BasePresenterImpl;
import common.ramlabs.namespace.permissions.CheckPermissionsInteractor;
import common.ramlabs.namespace.permissions.CheckPermissionsInteractorImpl;
import common.ramlabs.namespace.utils.AndroidUtils;
import common.ramlabs.namespace.utils.AppRater;
import common.ramlabs.namespace.utils.Log;
import oximeter.ramLabs.namespace.R;
import oximeter.ramLabs.namespace.interfaces.presenters.MainPresenter;
import oximeter.ramLabs.namespace.interfaces.presenters.OximeterPresenter;
import oximeter.ramLabs.namespace.interfaces.views.OximeterView;

public class OximeterPresenterImpl extends BasePresenterImpl implements OximeterPresenter {

    private OximeterView view;
    private MainPresenter mainPresenter;

    private boolean checkPermissionsWorkInProgress = false;

    private Runnable mTimerTask;
    private Handler mHandler;


    private Bitmap meterBck;
    private Bitmap meterBmp;
    private boolean IsDrawing = false;

    private float currentAltitudePercent;

    private int width;
    private final int refreshMilis = 75;
    private final int animationMilis = 1000;


    public OximeterPresenterImpl(OximeterView view, MainPresenter mainPresenter) {
        super(view);
        this.view = view;
        this.mainPresenter = mainPresenter;
    }

    @Override
    public void onReady() {
        super.onReady();

        StartTimer();
    }

    @Override
    public void onPause() {
        super.onPause();
        DisableTimer();
    }

    @Override
    public void onDestroy() {
        try {
            super.onDestroy();

            if (meterBck != null) {
                meterBck.recycle();
                meterBck = null;
            }

            if (meterBmp != null) {
                meterBmp.recycle();
                meterBmp = null;
            }

            System.gc();
        } catch (Exception ex) {
            //Log.e(TAG, "Error on onDestroy, err: " + ex.getMessage());
        }
    }

    @Override
    public void onSetAltitudeClick() {
        mainPresenter.onSetAltitudeClicked();
    }

    private float GetO2Percent(int altitude) {
        float o2 = 100f;

        if ((altitude > 0) && (altitude < 1000)) {
            o2 = GetO2Percent(altitude, 0, 1000, 100, 89);
        } else if ((altitude >= 1000) && (altitude < 2000)) {
            o2 = GetO2Percent(altitude, 1000, 2000, 89, 79);
        } else if ((altitude >= 2000) && (altitude < 3000)) {
            o2 = GetO2Percent(altitude, 2000, 3000, 79, 70);
        } else if ((altitude >= 3000) && (altitude < 4000)) {
            o2 = GetO2Percent(altitude, 3000, 4000, 70, 62);
        } else if ((altitude >= 4000) && (altitude < 5000)) {
            o2 = GetO2Percent(altitude, 4000, 5000, 62, 55);
        } else if ((altitude >= 5000) && (altitude < 6000)) {
            o2 = GetO2Percent(altitude, 5000, 6000, 55, 49);
        } else if ((altitude >= 6000) && (altitude < 7000)) {
            o2 = GetO2Percent(altitude, 6000, 7000, 49, 44);
        } else if ((altitude >= 7000) && (altitude < 8000)) {
            o2 = GetO2Percent(altitude, 7000, 8000, 44, 39);
        } else if ((altitude >= 8000)) {
            o2 = GetO2Percent(altitude, 8000, 9000, 39, 34);
        }

        if (o2 < 0f)
            o2 = 0f;

        return o2;
    }

    private float GetO2Percent(int altitude, int x1, int x2, int y1, int y2) {
        return ((float) (y2 - y1) / (float) (x2 - x1)) * (float) (altitude - x1) + (float) y1;
    }

    private float GetBoilPoint(int altitude) {
        float pressure = 29.921f * (float) Math.pow((1 - (6.8753f * 0.000001f * (altitude * 3.2808399f))), 5.2559f);
        return 49.161f * (float) Math.log(pressure) + 44.932f;
    }

    private void setLocationText(){
        if (isViewEnabled) {
            if (mainPresenter.getOximeterLocation() != null) {
                String text = Location.convert(mainPresenter.getOximeterLocation().getLatitude(), Location.FORMAT_SECONDS) + " , " + Location.convert(mainPresenter.getOximeterLocation().getLongitude(), Location.FORMAT_SECONDS);
                if (mainPresenter.getOximeterLocation().getAccuracy() > 0) {
                    text += " ( " + (int)mainPresenter.getOximeterLocation().getAccuracy() + "m )";
                }
                view.setLocationText(text);
            } else {
                view.setLocationText("");
            }
        }
    }

    private void StartTimer() {
        if (mTimerTask == null) {
            mHandler = new Handler();

            // Prepares view updates
            mTimerTask = new Runnable() {
                public void run() {
                    try {
                        width = (int)view.getOximeterBitmapWidth();
                        final int finalAltitude = mainPresenter.getOximeterAltitude();
                        final float nextStep = (finalAltitude - (finalAltitude * currentAltitudePercent)) / (animationMilis / refreshMilis);

                        if (nextStep >= 0.1f) {
                            if (!IsDrawing) {
                                Redraw(width, finalAltitude);
                            }
                            currentAltitudePercent += nextStep / (float) finalAltitude;
                            mHandler.postAtTime(this, SystemClock.uptimeMillis() + refreshMilis);
                        } else {
                            currentAltitudePercent = 1f;
                            Redraw(width, finalAltitude);
                            setLocationText();
                            DisableTimer();

                            AppRater.app_launched(getContext(), R.string.app_name,
                                    "oximeter.ramLabs.namespace",
                                    R.string.rate_this_app_title,
                                    R.string.rate_this_app_text,
                                    R.string.rate_this_app_later,
                                    R.string.rate_this_app_no);
                        }

                    } catch (Exception ex) {
//					    	Log.e(TAG, "Error on mTimerTask,  " + ex.getMessage());
                    }
                }
            };

            mTimerTask.run();
        }
    }

    private void DisableTimer() {
        //Log.i(TAG, "TrackerActivity DisableTimer");
        if (mTimerTask != null) {
            mHandler.removeCallbacks(mTimerTask);
            mTimerTask = null;
        }
    }

    private void Redraw(int side, int finalAltitude) {
        IsDrawing = true;

        int altitude = (int) (finalAltitude * currentAltitudePercent);
        float o2Percent = GetO2Percent(altitude) * currentAltitudePercent;
        float boilPoint = GetBoilPoint(altitude) * currentAltitudePercent;

        int green = (int) (255 * (o2Percent / 100f));
        int o2color = Color.argb(255, 255 - green, green, 0);

        //Draws the meter
        try {
            Paint myPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            myPaint.setStrokeWidth(5 * getContext().getResources().getDisplayMetrics().density);
            myPaint.setStyle(Paint.Style.FILL_AND_STROKE);
            myPaint.setTextSize(10 * getContext().getResources().getDisplayMetrics().density);

            meterBmp = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_4444);

            Canvas meterCanvas = new Canvas(meterBmp);

            final float minAngle = -(float) Math.PI * 10 / 8;
            final float maxAngle = (float) Math.PI * 2 / 8;
            final float angle = minAngle + ((maxAngle - minAngle) * (o2Percent / 100f));
            final float l = 3.3f;

            if (meterBck == null)
                meterBck = BitmapFactory.decodeResource(getContext().getResources(), R.drawable.meter);

            meterCanvas.drawBitmap(meterBck, 0, 0, null);

            myPaint.setColor(o2color);

            meterCanvas.drawLine(side / 2, side / 2, side / 2 + ((float) Math.cos(angle) * (float) side / l), side / 2 + ((float) Math.sin(angle) * (float) side / l), myPaint);

            if (isViewEnabled){
                view.setAltitude(altitude);
                view.setPercent(o2Percent, o2color);
                view.setBoilPoint(boilPoint);
                view.setOximeterBitmap(meterBmp);

                if (currentAltitudePercent == 1) {
                    view.showComment(altitude, o2color);
                }
            }

        } catch (Exception ex) {
            //Log.e(TAG, "Error on ShowOximeter,  " + ex.getMessage());
        }

        IsDrawing = false;
    }

    @Override
    public void onShareClick(){

        CheckPermissionsInteractor checkPermissionsInteractor= new CheckPermissionsInteractorImpl();
        if (AndroidUtils.mustCheckPermissions() && !checkPermissionsInteractor.isPermissionGranted(CheckPermissionsInteractorImpl.Permission.writeStorage, getContext())) {
            checkAppPermissions();
        } else {
            oximeterToPng();
        }

    }

    @Override
    public void onSearchClick() {
        mainPresenter.onSearchClick();
    }

    @Override
    public void onRamLabsClick() {
        mainPresenter.onRamLabsClick();
    }

    private void checkAppPermissions() {

        CheckPermissionsInteractor checkPermissionsInteractor= new CheckPermissionsInteractorImpl();
        if (!checkPermissionsWorkInProgress && !checkPermissionsInteractor.hasPendingPermissionRequests()) {

            checkPermissionsWorkInProgress = true;
            checkPermissionsInteractor.checkAppPermissions(new PermissionListener() {
                @Override
                public void onPermissionGranted(PermissionGrantedResponse response) {
                    checkPermissionsWorkInProgress = false;

                    if (isViewEnabled) {
                        final Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                oximeterToPng();
                            }
                        }, 300);
                    }
                }

                @Override
                public void onPermissionDenied(PermissionDeniedResponse response) {
                    checkPermissionsWorkInProgress = false;
                }

                @Override
                public void onPermissionRationaleShouldBeShown(PermissionRequest permission, PermissionToken token) {
                    token.continuePermissionRequest();
                    checkPermissionsWorkInProgress = false;
                }
            }, CheckPermissionsInteractorImpl.Permission.writeStorage);
        }
    }

    private void oximeterToPng () {
        // Some constants
        final int finalAltitude = mainPresenter.getOximeterAltitude();
        final String SCREENSHOTS_LOCATIONS = (new File(Environment.getExternalStorageDirectory(), getContext().getString(R.string.app_main_photo_folder))).getAbsolutePath();


        Paint myPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        myPaint.setStrokeWidth(5 * getContext().getResources().getDisplayMetrics().density);
        myPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        myPaint.setTextSize(20 * getContext().getResources().getDisplayMetrics().density);
        myPaint.setColor(Color.WHITE);

        Bitmap bck = BitmapFactory.decodeResource(getContext().getResources(), R.drawable.main480x800_share);

        final int side = bck.getWidth() / 2;

        meterBmp = Bitmap.createBitmap(bck.getWidth(), bck.getHeight(), Bitmap.Config.ARGB_4444);
        Canvas meterCanvas = new Canvas(meterBmp);

        final float o2Percent = GetO2Percent(finalAltitude);
        final float minAngle = -(float) Math.PI * 10 / 8;
        final float maxAngle = (float) Math.PI * 2 / 8;
        final float angle = minAngle + ((maxAngle - minAngle) * (o2Percent / 100f));
        final float l = 3.3f;

        int green = (int) (255 * (o2Percent / 100f));
        int o2color = Color.argb(255, 255 - green, green, 0);

        if (meterBck == null)
            meterBck = BitmapFactory.decodeResource(getContext().getResources(), R.drawable.meter);

        meterCanvas.drawBitmap(bck, 0, 0, null);


        final float meterX = side - (meterBck.getWidth() / 2);
        final float meterY = (bck.getHeight() / 2) - (meterBck.getWidth() / 2);

        meterCanvas.drawBitmap(meterBck, meterX, meterY, null);

        myPaint.setColor(o2color);

        meterCanvas.drawLine(meterX + side / 2, meterY + side / 2, meterX + side / 2 + ((float) Math.cos(angle) * (float) side / l), meterY + side / 2 + ((float) Math.sin(angle) * (float) side / l), myPaint);

        myPaint.setColor(Color.WHITE);
        myPaint.setStrokeWidth(1);
        myPaint.setTextSize(25 * getContext().getResources().getDisplayMetrics().density);
        meterCanvas.drawText(getContext().getString(R.string.altitude) + " " + finalAltitude + "m / " + (int) (finalAltitude * 3.2808399f) + "f", side / 4f, side, myPaint);
        myPaint.setTextSize(30 * getContext().getResources().getDisplayMetrics().density);
        meterCanvas.drawText(getContext().getString(R.string.percent_desc), side / 4f, bck.getHeight() - side * 0.9f, myPaint);
        myPaint.setTextSize(40 * getContext().getResources().getDisplayMetrics().density);
        myPaint.setColor(o2color);
        meterCanvas.drawText(String.format(Locale.getDefault(), "%.1f", o2Percent) + "%", side / 1.4f, bck.getHeight() - side * 0.6f, myPaint);

        // Save to the file system
        FileOutputStream fos;
        try {
            final File sddir = new File(SCREENSHOTS_LOCATIONS);
            if (!sddir.exists()) {
                sddir.mkdirs();
            }

            String tmpUri = SCREENSHOTS_LOCATIONS + "/" + System.currentTimeMillis() + ".jpg";
            fos = new FileOutputStream(tmpUri);
            meterBmp.compress(Bitmap.CompressFormat.JPEG, 90, fos);

            fos.flush();
            fos.close();

            if (isViewEnabled){
                view.showShare (tmpUri);
            }

        } catch (OutOfMemoryError e) {
            Log.e("oximeterToPng Error OutOfMemoryError: ", e);
        } catch (IOException e) {
            Log.e("oximeterToPng Error FileNotFoundException: ", e);
        } catch (Exception e) {
            Log.e("oximeterToPng Error IOException: ", e);
        }
    }
}
