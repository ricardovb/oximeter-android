package oximeter.ramLabs.namespace.presenters;

import android.os.Handler;
import android.os.Message;

import java.lang.ref.WeakReference;

import common.ramlabs.namespace.base.BasePresenterImpl;
import common.ramlabs.namespace.location.GpsEngine;
import common.ramlabs.namespace.utils.Log;
import oximeter.ramLabs.namespace.interfaces.presenters.GetLocationPresenter;
import oximeter.ramLabs.namespace.interfaces.presenters.MainPresenter;
import oximeter.ramLabs.namespace.interfaces.views.GetLocationView;

public class GetLocationPresenterImpl extends BasePresenterImpl implements GetLocationPresenter {

    private GetLocationView view;
    private MainPresenter mainPresenter;

    private boolean LocationCommited;
    private boolean UseLastKnowLocation = true;

    private GpsEngineHandler handler;

    public GetLocationPresenterImpl(GetLocationView view, MainPresenter mainPresenter) {
        super(view);
        this.view = view;
        this.mainPresenter = mainPresenter;
    }

    @Override
    public void onReady() {
        super.onReady();

        enableGps();
    }

    @Override
    public void onPause() {
        super.onPause();
        GpsEngine.GetInstance(getContext(), handler).DisableGPS();
    }

    private void enableGps() {
        handler = new GpsEngineHandler(this);
        GpsEngine.GetInstance(getContext(), handler).ConnectHandler(getContext(), handler);
        GpsEngine.GetInstance(getContext(), handler).EnableGPS(true, UseLastKnowLocation, false);
    }

    @Override
    public void onLocationServicesStarted() {
        if (isViewEnabled) {
            view.showGpsStarted();
        }
    }

    @Override
    public void onLocationReceived() {
        if ((GpsEngine.Location != null) && (GpsEngine.IsEnabled)) {
            try {
                if (GpsEngine.Location.hasAltitude()) {
                    GpsEngine.GetInstance(getContext(), handler).DisableGPS();

                    mainPresenter.onLocationReceived(GpsEngine.Location);

                    LocationCommited = true;
                }
            } catch (Exception ex) {
                Log.e("Error on commitLocation: ", ex);
            }
        }
    }

    @Override
    public void onLocationServicesError() {
        if (isViewEnabled) {
            view.showLocationErrorDialog();
        }
    }

    @Override
    public void onLocationServicesDisabled() {
        if (isViewEnabled) {
            view.showProviderDisabledDialog();
        }
    }

    @Override
    public void onGpsProviderDisabled() {
        if (isViewEnabled) {
            view.showGpsProviderDisabledDialog();
        }
    }

    @Override
    public void onRequestShowSettings() {
        if (isViewEnabled) {
            view.showLocationSettings();
        }
    }

    @Override
    public void onLocationNotAvailable() {
        if (isViewEnabled) {
            view.showLocationNotAvaliable();
        }
    }

    @Override
    public void onElapsedTime() {
        if (isViewEnabled) {
            view.showRestingTime(GpsEngine.RestingSecs);
        }
    }

    @Override
    public void onAbortClicked() {
        if (!LocationCommited){
            GpsEngine.GetInstance(getContext(), handler).DisableGPS();
            mainPresenter.onSetAltitudeClicked();
        }
    }

    static class GpsEngineHandler extends Handler {
        private final WeakReference<GetLocationPresenterImpl> mThis;

        GpsEngineHandler(GetLocationPresenterImpl _this) {
            mThis = new WeakReference<>(_this);
        }

        @Override
        public void handleMessage(Message msg) {
            GetLocationPresenterImpl _this = mThis.get();
            if (_this != null) {
                if (msg.what == 0) {
                    //Location services started
                    _this.onLocationServicesStarted();
                } else if (msg.what == 1) {
                    //Gps Location recived
                    _this.onLocationReceived();
                } else if (msg.what == -1) {
                    //Can't get location from location services
                    _this.onLocationServicesError();
                } else if (msg.what == -2) {
                    //Gps Location services disabled
                    _this.onGpsProviderDisabled();
                } else if (msg.what == -3) {
                    //Location services disabled
                    _this.onLocationServicesDisabled();
                } else if (msg.what == -4) {
                    //Gps Location services disabled, can't continue
                    _this.onRequestShowSettings();
                } else if (msg.what == -5) {
                    _this.onLocationNotAvailable();
                } else if (msg.what == -6) {
                    _this.onElapsedTime();
                }
            }
        }
    }

}
