package oximeter.ramLabs.namespace.views.fragments;


import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.util.Locale;

import butterknife.Bind;
import butterknife.ButterKnife;
import common.ramlabs.namespace.base.BaseFragment;
import oximeter.ramLabs.namespace.R;
import oximeter.ramLabs.namespace.interfaces.presenters.OximeterPresenter;
import oximeter.ramLabs.namespace.interfaces.views.MainView;
import oximeter.ramLabs.namespace.interfaces.views.OximeterView;
import oximeter.ramLabs.namespace.presenters.OximeterPresenterImpl;

/**
 * A simple {@link Fragment} subclass.
 */
public class OximeterFragment extends BaseFragment implements OximeterView {

    OximeterPresenter presenter;

    @Bind(R.id.textAltitudeValue)
    TextView textAltitudeValue;
    @Bind(R.id.meterImageView)
    ImageView meterImageView;
    @Bind(R.id.textPercentValue)
    TextView textPercentValue;
    @Bind(R.id.shareButton)
    ImageButton shareButton;
    @Bind(R.id.buttonSetAltitude2)
    Button buttonSetAltitude2;
    @Bind(R.id.textBoilPoint)
    TextView textBoilPoint;
    @Bind(R.id.textComment)
    TextView textComment;
    @Bind(R.id.buttonShowSearch)
    Button buttonShowSearch;
    @Bind(R.id.textLocation)
    TextView textLocation;
    @Bind(R.id.powereByRamlabs)
    RelativeLayout powereByRamlabs;

    public OximeterFragment() {
        // Required empty public constructor
    }

    public static OximeterFragment newInstance() {
        OximeterFragment fragment = new OximeterFragment();
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        presenter = new OximeterPresenterImpl(this, ((MainView) getActivity()).getPresenter());
        super.initializePresenter(presenter);
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_oximeter, container, false);
        ButterKnife.bind(this, view);

        shareButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                presenter.onShareClick();
            }
        });

        buttonSetAltitude2.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                presenter.onSetAltitudeClick();
            }
        });

        buttonShowSearch.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                presenter.onSearchClick();
            }
        });

        powereByRamlabs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                presenter.onRamLabsClick();
            }
        });
        return view;
    }

    @Override
    public void setAltitude(int altitude) {
        textAltitudeValue.setText(altitude + "m / " + (int) (altitude * 3.2808399f) + "f");
    }

    @Override
    public void setLocationText(String locationText) {
        if (!locationText.isEmpty()) {
            textLocation.setText(locationText);
            textLocation.setVisibility(View.VISIBLE);
        } else {
            textLocation.setVisibility(View.GONE);
        }
    }

    @Override
    public void showComment(int altitude, int o2color) {
        textAltitudeValue.setText(altitude + "m / " + (int) (altitude * 3.2808399f) + "f");

        if (altitude >= 3000) {
            if (altitude < 4000) {
                textComment.setText(getString(R.string.altitude_3000));
            } else if ((altitude >= 4000) && (altitude < 5000)) {
                textComment.setText(getString(R.string.altitude_4000));
            } else if ((altitude >= 5000) && (altitude < 6000)) {
                textComment.setText(getString(R.string.altitude_5000));
            } else if ((altitude >= 6000) && (altitude < 7800)) {
                textComment.setText(getString(R.string.altitude_6000));
            } else if (altitude >= 7800) {
                textComment.setText(getString(R.string.altitude_7800));
            }
            textComment.setTextColor(o2color);
            textComment.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void setPercent(float o2Percent, int o2color) {
        textPercentValue.setText(String.format(Locale.ENGLISH, "%.1f", o2Percent) + "%");
        textPercentValue.setTextColor(o2color);
    }

    @Override
    public void setBoilPoint(float boilPoint) {
        textBoilPoint.setText(getString(R.string.boil_point) + " " + String.format(Locale.ENGLISH, "%.1f", (100f / (212f - 32f) * (boilPoint - 32f))) + "ºC / " + String.format(Locale.ENGLISH, "%.1f", boilPoint) + "ºF");
    }

    @Override
    public void setOximeterBitmap(Bitmap bmp) {
        meterImageView.setImageDrawable(new BitmapDrawable(getResources(), bmp));
        meterImageView.invalidate();
    }

    @Override
    public float getOximeterBitmapWidth() {
        return meterImageView.getWidth();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        ButterKnife.unbind(this);
    }

    @Override
    public void showShare(String path) {
        getActivity().sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.parse(path)));

        //Launch share dialog
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("image/jpeg");
        share.putExtra(Intent.EXTRA_STREAM, Uri.parse(path));
        startActivityForResult(Intent.createChooser(share, getString(R.string.share)), 0);
    }
}
