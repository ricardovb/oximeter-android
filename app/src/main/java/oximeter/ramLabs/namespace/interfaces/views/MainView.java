package oximeter.ramLabs.namespace.interfaces.views;

import common.ramlabs.namespace.base.interfaces.views.IBaseActivity;
import oximeter.ramLabs.namespace.interfaces.presenters.MainPresenter;

public interface MainView extends IBaseActivity {

    void showPermissionsDisclaimer ();

    void showGettingLocation ();

    void showSetAltitude ();

    void showOximeter ();

    void showSearchPoi ();

    MainPresenter getPresenter ();

    void showAds();

    void showRamLabsOnGPlay();

    void showWorldSummitsOnGPlay();
}
