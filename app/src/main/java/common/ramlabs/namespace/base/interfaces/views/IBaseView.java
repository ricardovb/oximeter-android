package common.ramlabs.namespace.base.interfaces.views;

import android.content.Context;
import android.os.Bundle;

import common.ramlabs.namespace.base.interfaces.presenters.BasePresenter;

public interface IBaseView {

    void initializePresenter(BasePresenter presenter);

    void onCreate(Bundle savedInstanceState);

    void onResume();

    void onPause();

    void onDestroy();

    void onReady(); // Must be called either onCreate (Activity) or onCreateView (Fragment) at the last sentence

    Context getContext();
}
