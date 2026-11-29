package oximeter.ramLabs.namespace.views.activities;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentTransaction;
import android.view.KeyEvent;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;

import butterknife.ButterKnife;
import common.ramlabs.namespace.base.BaseActivity;
import common.ramlabs.namespace.utils.AndroidUtils;
import oximeter.ramLabs.namespace.R;
import oximeter.ramLabs.namespace.interfaces.presenters.MainPresenter;
import oximeter.ramLabs.namespace.interfaces.views.MainView;
import oximeter.ramLabs.namespace.presenters.MainPresenterImpl;
import oximeter.ramLabs.namespace.views.fragments.GetLocationFragment;
import oximeter.ramLabs.namespace.views.fragments.OximeterFragment;
import oximeter.ramLabs.namespace.views.fragments.PermissionsDisclaimerFragment;
import oximeter.ramLabs.namespace.views.fragments.SearchPoiFragment;

public class MainActivity extends BaseActivity implements MainView {

    MainPresenter presenter;

    AdView adView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_main);
        ButterKnife.bind(this);

        presenter = new MainPresenterImpl(this);
        super.initializePresenter(presenter);
        super.onCreate(savedInstanceState);
    }

    @Override
    public void showPermissionsDisclaimer() {
        replaceWithFragment(PermissionsDisclaimerFragment.newInstance());
        //pager.setCurrentItem(DISCLAIMER);
    }

    @Override
    public void showGettingLocation() {
        replaceWithFragment(GetLocationFragment.newInstance());
        //pager.setCurrentItem(GETLOCATION);
    }

    @Override
    public void showSetAltitude() {
        final AlertDialog.Builder alert = new AlertDialog.Builder(this);

        alert.setTitle(getString(R.string.app_name));
        alert.setMessage(getString(R.string.app_map_setAltitude));

        LinearLayout linear = new LinearLayout(this);

        linear.setOrientation(LinearLayout.VERTICAL);
        final TextView text = new TextView(this);
        text.setText(getString(R.string.altitude));

        final int dps = AndroidUtils.dpToPx(getContext(), 24);
        text.setPadding(dps, dps, dps, dps);
        linear.addView(text);

        final int step = 5;
        final int max = 9000;
        final int min = 0;

        final SeekBar seekbar = new SeekBar(this);
        seekbar.setMax((max - min) / step);
        seekbar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress,
                                                  boolean fromUser) {
                        int altitude = min + (seekbar.getProgress() * step);
                        text.setText(getString(R.string.altitude) + altitude + " m");
                        text.invalidate();
                    }
                });

        linear.addView(seekbar);
        alert.setView(linear);

        alert.setPositiveButton(getString(android.R.string.ok), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                int altitude = min + (seekbar.getProgress() * step);
                presenter.setOximeterAltitude(altitude);
                showOximeter();
            }
        });

        alert.setNegativeButton(getString(android.R.string.cancel), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                showGettingLocation();
            }
        });

        alert.setOnKeyListener(new Dialog.OnKeyListener() {
            public boolean onKey(DialogInterface arg0, int keyCode,
                                 KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    arg0.dismiss();
                    showGettingLocation();
                }
                return true;
            }
        });

        alert.show();
    }

    @Override
    public void showOximeter() {
        replaceWithFragment(OximeterFragment.newInstance());
    }

    @Override
    public void showSearchPoi() {
        replaceWithFragment(SearchPoiFragment.newInstance());
    }

    private void replaceWithFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();

        // Replace whatever is in the fragment_container view with this fragment,
        // and add the transaction to the back stack so the user can navigate back
        transaction.replace(R.id.fragment_container, fragment);
        //transaction.addToBackStack(null);

        // Commit the transaction
        transaction.commit();
    }

    @Override
    public MainPresenter getPresenter() {
        return presenter;
    }

    @Override
    public void showAds() {
        try {
            if (adView == null) {
                // Crear adView.
                adView = new AdView(this);
                adView.setAdUnitId("YOUR_ADMOB_AD_UNIT_ID");
                adView.setAdSize(AdSize.BANNER);

                // Añadirle adView.
                LinearLayout layout = (LinearLayout) findViewById(R.id.linearLayoutAd);
                layout.addView(adView);

                // Iniciar una solicitud genérica.
                AdRequest adRequest = new AdRequest.Builder().build();

                // Cargar adView con la solicitud de anuncio.
                adView.loadAd(adRequest);
            }

            adView.setVisibility(LinearLayout.VISIBLE);
        } catch (Exception ex) {
            //Log.e("Error on ShowAds(),  ", ex);
        }
    }

    @Override
    public void showRamLabsOnGPlay() {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/developer?id=RamLabs")));
    }

    @Override
    public void showWorldSummitsOnGPlay() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=worldsummits.ramLabs.namespace")));
        } catch (ActivityNotFoundException anfe) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("http://play.google.com/store/apps/details?id=worldsummits.ramLabs.namespace")));
        }
    }
}
