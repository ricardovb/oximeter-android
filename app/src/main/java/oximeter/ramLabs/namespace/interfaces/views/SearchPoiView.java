package oximeter.ramLabs.namespace.interfaces.views;

import java.util.List;

import common.ramlabs.namespace.base.interfaces.views.IBaseFragment;
import oximeter.ramLabs.namespace.domain.PointOfInterest;

public interface SearchPoiView extends IBaseFragment {
    void refreshAdapter(List<PointOfInterest> data);
    void showProgress();
    void hideProgress();
}
