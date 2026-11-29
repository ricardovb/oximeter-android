package common.ramlabs.namespace.base;

import android.content.Context;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;

import common.ramlabs.namespace.base.interfaces.presenters.BasePresenter;
import common.ramlabs.namespace.base.interfaces.views.IBaseView;
import oximeter.ramLabs.namespace.OximeterApp;

public class BasePresenterImpl implements BasePresenter {

    private IBaseView view;

    protected boolean isViewEnabled;
    private Tracker gaTracker;

    public BasePresenterImpl(IBaseView view) {
        this.view = view;
        isViewEnabled = true;

        try {
            // Obtain the shared Tracker instance.
            gaTracker = OximeterApp.getApplication().getDefaultTracker();
        } catch (Exception ignored) {
        }
    }

    protected Context getContext() {
        return view.getContext();
    }

    @Override
    public void onCreate() {

    }

    @Override
    public void onResume() {
        try {
            gaTracker.setScreenName(getContext().getClass().getCanonicalName());
            gaTracker.send(new HitBuilders.ScreenViewBuilder().build());
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onPause() {

    }

    @Override
    public void onDestroy() {
        isViewEnabled = false;
    }

    @Override
    public void onCreateView() {

    }

    @Override
    public void onViewCreated() {
        if (isViewEnabled) {
            view.onReady();
        }
    }

    @Override
    public void onReady() {

    }

    @Override
    public void sendGAEvent(String category, String action) {
        try {
            gaTracker.send(new HitBuilders.EventBuilder()
                    .setCategory(category)
                    .setAction(action)
                    .build());
        } catch (Exception ignored) {
        }
    }
}
