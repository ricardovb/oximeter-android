package oximeter.ramLabs.namespace.presenters;

import android.location.Location;
import android.os.Handler;

import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.single.PermissionListener;

import common.ramlabs.namespace.base.BasePresenterImpl;
import common.ramlabs.namespace.permissions.CheckPermissionsInteractor;
import common.ramlabs.namespace.permissions.CheckPermissionsInteractorImpl;
import common.ramlabs.namespace.utils.AndroidUtils;
import common.ramlabs.namespace.utils.Metrics;
import oximeter.ramLabs.namespace.interfaces.presenters.MainPresenter;
import oximeter.ramLabs.namespace.interfaces.views.MainView;

public class MainPresenterImpl extends BasePresenterImpl implements MainPresenter {

    MainView view;

    private boolean checkPermissionsWorkInProgress = false;
    private int finalAltitude = -1;
    private Location finalLocation;
    CheckPermissionsInteractor checkPermissionsInteractor;

    public MainPresenterImpl(MainView view) {
        super(view);
        this.view = view;
        checkPermissionsInteractor= new CheckPermissionsInteractorImpl();
    }

    @Override
    public void onReady() {
        super.onReady();
        if (isViewEnabled) {
            view.showAds();

            if (AndroidUtils.mustCheckPermissions() && !checkPermissionsInteractor.isPermissionGranted(CheckPermissionsInteractorImpl.Permission.readLocation, getContext())) {
                view.showPermissionsDisclaimer();
            } else {
                if (finalAltitude < 0) {
                    showGetLocation();
                } else {
                    view.showOximeter();
                }
            }
        }
    }

    private void checkAppPermissions() {

        if (!checkPermissionsWorkInProgress && !checkPermissionsInteractor.hasPendingPermissionRequests()) {

            checkPermissionsWorkInProgress = true;
            checkPermissionsInteractor.checkAppPermissions(new PermissionListener() {
                @Override
                public void onPermissionGranted(PermissionGrantedResponse response) {
                    checkPermissionsWorkInProgress = false;

                    sendGAEvent("Permissions", "Granted");

                    final Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            showGetLocation();
                        }
                    }, 650);
                }

                @Override
                public void onPermissionDenied(PermissionDeniedResponse response) {
                    checkPermissionsWorkInProgress = false;

                    sendGAEvent("Permissions", "Denied");

                    onSetAltitudeClicked();
                }

                @Override
                public void onPermissionRationaleShouldBeShown(PermissionRequest permission, PermissionToken token) {
                    token.continuePermissionRequest();
                    checkPermissionsWorkInProgress = false;
                }
            }, CheckPermissionsInteractorImpl.Permission.readLocation);
        }
    }

    @Override
    public void onPermisionDisclaimerContinueClick() {
        sendGAEvent("Permissions", "Start");
        checkAppPermissions();
    }

    private void showGetLocation() {
        sendGAEvent("Location", "Start");

        if (isViewEnabled) {
            view.showGettingLocation();
        }
    }

    @Override
    public void onLocationReceived(Location location) {
        if ((location != null) && (location.hasAltitude())) {
            finalAltitude = ((int) location.getAltitude());
            finalLocation = location;

            if (location.getAccuracy() > 0) {
                sendGAEvent("Location", "Received");
            }

            if (isViewEnabled) {
                view.showOximeter();
            }
        }
    }

    @Override
    public void onSetAltitudeClicked() {
        if (isViewEnabled) {
            sendGAEvent("Altitude", "Start");
            view.showSetAltitude();
        }
    }

    @Override
    public void setOximeterAltitude(int altitude) {
        finalAltitude = Metrics.CropValue(altitude, 5, 9000);
        sendGAEvent("Altitude", "SetAltitude: " + finalAltitude);
        finalLocation = null;
    }

    @Override
    public int getOximeterAltitude() {
        return finalAltitude;
    }

    @Override
    public Location getOximeterLocation() {
        return finalLocation;
    }

    @Override
    public void onSearchClick() {
        if (isViewEnabled) {
            sendGAEvent("SearchPoi", "Start");
            view.showSearchPoi();
        }
    }

    @Override
    public void onRamLabsClick() {
        if (isViewEnabled) {
            sendGAEvent("Link", "Ramlabs");
            view.showRamLabsOnGPlay();
        }
    }

    @Override
    public void onWorldSummitsClick() {
        if (isViewEnabled) {
            sendGAEvent("Link", "WorldSummits");
            view.showWorldSummitsOnGPlay();
        }
    }
}
