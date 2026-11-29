package common.ramlabs.namespace.base.interfaces.presenters;

public interface BasePresenter {

    void onCreate();

    void onResume();

    void onPause();

    void onDestroy();

    void onCreateView();

    void onViewCreated();

    void onReady();

    void sendGAEvent(String category, String action);
}
