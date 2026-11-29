package oximeter.ramLabs.namespace.interfaces.presenters;

import common.ramlabs.namespace.base.interfaces.presenters.BasePresenter;

public interface SearchPoiPresenter extends BasePresenter {

    void onSearchClick(String searchStr);

    void onPoiClicked(int position);

    void onWorldSummitsClick();
}
