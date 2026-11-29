package oximeter.ramLabs.namespace.interfaces.presenters;

import common.ramlabs.namespace.base.interfaces.presenters.BasePresenter;

public interface GetLocationPresenter extends BasePresenter {

    void onLocationServicesStarted();

    void onLocationReceived ();

    void onLocationServicesError();

    void onLocationServicesDisabled();

    void onGpsProviderDisabled();

    void onRequestShowSettings();

    void onLocationNotAvailable();

    void onElapsedTime();

    void onAbortClicked();
}
