package oximeter.ramLabs.namespace.interfaces.views;

import common.ramlabs.namespace.base.interfaces.views.IBaseFragment;

public interface GetLocationView extends IBaseFragment {

    void showGpsStarted();

    void showGpsProviderDisabledDialog();

    void showProviderDisabledDialog();

    void showLocationErrorDialog();

    void showLocationSettings();

    void showLocationNotAvaliable();

    void showRestingTime(int restingSecs)
    ;
}
