package common.ramlabs.namespace.base;

import android.content.Context;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;

import common.ramlabs.namespace.base.interfaces.presenters.BasePresenter;
import common.ramlabs.namespace.base.interfaces.views.IBaseActivity;

public abstract class BaseActivity extends AppCompatActivity implements IBaseActivity {

    protected BasePresenter presenter;

    //private ProgressDialog m_ProgressDialog = null;

    @Override
    public void initializePresenter(BasePresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (presenter == null)
            presenter = new BasePresenterImpl(this);

        presenter.onCreate();
        presenter.onViewCreated();
    }

    @Override
    public void attachBaseContext(Context newBase) {
        super.attachBaseContext(newBase);
    }

    @Override
    public void onPause() {
        super.onPause();
        presenter.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        presenter.onResume();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        presenter.onDestroy();
    }

    @Override
    public void onReady() {
        presenter.onReady();
    }

    @Override
    public Context getContext() {
        return this;
    }


//    protected void ShowProgress() {
//        if (m_ProgressDialog == null)
//            m_ProgressDialog = ProgressDialog.show(BaseActivity.this,
//                    getString(R.string.activity_pleasewait), getString(R.string.activity_converting), true);
//    }
//
//    protected void HideProgress() {
//        if (m_ProgressDialog != null) {
//            m_ProgressDialog.dismiss();
//            m_ProgressDialog = null;
//        }
//    }
}
