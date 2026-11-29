package oximeter.ramLabs.namespace.presenters;

import java.util.ArrayList;
import java.util.List;

import common.ramlabs.namespace.base.BasePresenterImpl;
import common.ramlabs.namespace.webService.ResponseListener;
import oximeter.ramLabs.namespace.domain.PointOfInterest;
import oximeter.ramLabs.namespace.interfaces.presenters.MainPresenter;
import oximeter.ramLabs.namespace.interfaces.presenters.SearchPoiPresenter;
import oximeter.ramLabs.namespace.interfaces.views.SearchPoiView;
import oximeter.ramLabs.namespace.webService.SearchPoisTaskImpl;

public class SearchPoiPresenterImpl extends BasePresenterImpl implements SearchPoiPresenter {

    SearchPoiView view;
    MainPresenter mainPresenter;

    protected List<PointOfInterest> pois;

    boolean workInProgress;

    SearchPoisTaskImpl call;

    public SearchPoiPresenterImpl(SearchPoiView view, MainPresenter mainPresenter) {
        super(view);
        this.view = view;
        this.mainPresenter = mainPresenter;
        pois = new ArrayList<>();
    }

    @Override
    public void onSearchClick(String searchStr) {
        if (!workInProgress) {
            if (!searchStr.isEmpty()) {
                sendGAEvent("Search", searchStr);
                search (searchStr);
            }
        }
    }

    @Override
    public void onPoiClicked(int position) {
        if (position >= 0 && position < pois.size()) {
            PointOfInterest poi = pois.get(position);
            sendGAEvent("PoiClicked", poi.GetName());
            mainPresenter.onLocationReceived(poi.getLocation());
        }
    }

    @Override
    public void onWorldSummitsClick() {
        mainPresenter.onWorldSummitsClick();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (call != null) {
            call.cancel(true);
        }
    }

    private void search (String searchStr) {

        if (isViewEnabled) {
            view.showProgress();
        }

        call = new SearchPoisTaskImpl(searchStr, new ResponseListener<List<PointOfInterest>>() {
            @Override
            public void onSuccess(List<PointOfInterest> data) {
                if (isViewEnabled) {
                    pois = data;
                    view.hideProgress();
                    view.refreshAdapter(data);
                }
            }

            @Override
            public void onError() {
                if (isViewEnabled) {
                    view.hideProgress();
                }
            }
        });

        call.execute();
    }
}
