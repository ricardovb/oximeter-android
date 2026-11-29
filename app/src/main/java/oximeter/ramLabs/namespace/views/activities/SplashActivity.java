package oximeter.ramLabs.namespace.views.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import common.ramlabs.namespace.base.BaseActivity;
import common.ramlabs.namespace.base.BasePresenterImpl;
import oximeter.ramLabs.namespace.R;

public class SplashActivity extends BaseActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_splash);

        presenter = new BasePresenterImpl(this);
        super.initializePresenter(presenter);
        super.onCreate(savedInstanceState);

        //Show snack bar verify email
        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                goMain();
            }
        }, 650);
    }

    private void goMain() {
        startActivity(new Intent(this, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

}
