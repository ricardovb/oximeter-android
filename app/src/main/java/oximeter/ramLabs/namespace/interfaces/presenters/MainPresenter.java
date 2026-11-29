package oximeter.ramLabs.namespace.interfaces.presenters;

import android.location.Location;

import common.ramlabs.namespace.base.interfaces.presenters.BasePresenter;

public interface MainPresenter extends BasePresenter {

    void onPermisionDisclaimerContinueClick ();

    void onLocationReceived (Location location);

    void onSetAltitudeClicked();

    void setOximeterAltitude(int altitude);

    int getOximeterAltitude();

    Location getOximeterLocation();

    void onSearchClick();

    void onRamLabsClick();

    void onWorldSummitsClick();
}
