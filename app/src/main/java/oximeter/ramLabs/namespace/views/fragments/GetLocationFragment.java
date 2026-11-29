package oximeter.ramLabs.namespace.views.fragments;


import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import butterknife.Bind;
import butterknife.ButterKnife;
import common.ramlabs.namespace.base.BaseFragment;
import oximeter.ramLabs.namespace.R;
import oximeter.ramLabs.namespace.interfaces.presenters.GetLocationPresenter;
import oximeter.ramLabs.namespace.interfaces.views.GetLocationView;
import oximeter.ramLabs.namespace.interfaces.views.MainView;
import oximeter.ramLabs.namespace.presenters.GetLocationPresenterImpl;

/**
 * A simple {@link Fragment} subclass.
 */
public class GetLocationFragment extends BaseFragment implements GetLocationView {

    GetLocationPresenter presenter;
    @Bind(R.id.textViewMsg)
    TextView textViewMsg;
    @Bind(R.id.blankImageView)
    ImageView blankImageView;
    @Bind(R.id.buttonSetAltitude)
    Button buttonSetAltitude;

    private AnimationDrawable yourAnimation;

    public GetLocationFragment() {
        // Required empty public constructor
    }

    public static GetLocationFragment newInstance() {
        GetLocationFragment fragment = new GetLocationFragment();
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        presenter = new GetLocationPresenterImpl(this, ((MainView) getActivity()).getPresenter());
        super.initializePresenter(presenter);
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_getlocation, container, false);
        ButterKnife.bind(this, view);

        startAnimation();

        buttonSetAltitude.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                presenter.onAbortClicked();
            }
        });

        return view;
    }

    private void startAnimation() {
        blankImageView.setBackgroundResource(R.drawable.getting_position);
        yourAnimation = (AnimationDrawable) blankImageView.getBackground();
        blankImageView.post(new Runnable() {
            public void run() {
                yourAnimation.start();
            }
        });
    }

    @Override
    public void showGpsStarted() {
        textViewMsg.setText(getString(R.string.app_main_location_get));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        ButterKnife.unbind(this);
    }

    @Override
    public void showGpsProviderDisabledDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle(getString(R.string.app_name))
                .setMessage(getString(R.string.app_main_gps_disabled))
                .setPositiveButton(getString(R.string.app_main_location_btnsettings), new DialogInterface.OnClickListener() {

                    public void onClick(DialogInterface dialog, int id) {
                        showLocationSettings();
                    }

                })
                .setNegativeButton(getString(R.string.disclaimer_activity_btncontinue), new DialogInterface.OnClickListener() {

                    public void onClick(DialogInterface dialog, int id) {
                        presenter.onResume();
                    }

                })
                .show();
    }

    @Override
    public void showProviderDisabledDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle(getString(R.string.app_name))
                .setMessage(getString(R.string.app_main_location_disabled))
                .setPositiveButton(getString(R.string.app_main_location_btnsettings), new DialogInterface.OnClickListener() {

                    public void onClick(DialogInterface dialog, int id) {
                        showLocationSettings();
                    }

                })
                .setNegativeButton(getString(R.string.back), new DialogInterface.OnClickListener() {

                    public void onClick(DialogInterface dialog, int id) {
                        presenter.onAbortClicked();
                    }

                })
                .show();
    }

    @Override
    public void showLocationErrorDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle(getString(R.string.app_name))
                .setMessage(getString(R.string.app_main_location_error))
                .setPositiveButton(getString(R.string.app_main_location_btntryget), new DialogInterface.OnClickListener() {

                    public void onClick(DialogInterface dialog, int id) {
                        presenter.onResume();
                    }

                })
                .setNegativeButton(getString(R.string.back), new DialogInterface.OnClickListener() {

                    public void onClick(DialogInterface dialog, int id) {
                        presenter.onAbortClicked();
                    }

                })
                .show();
    }

    @Override
    public void showLocationSettings() {
        /* bring up the GPS settings */
        Intent intent = new Intent(
                android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
        startActivityForResult(intent, 1);
    }

    @Override
    public void showLocationNotAvaliable() {
        Toast.makeText(getContext(), getString(R.string.app_main_location_notavaliable), Toast.LENGTH_LONG).show();
    }

    @Override
    public void showRestingTime(int restingSecs) {
        textViewMsg.setText(getString(R.string.app_main_location_get) + " - " + restingSecs + "s");
    }
}
