package oximeter.ramLabs.namespace.views.fragments;


import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import butterknife.Bind;
import butterknife.ButterKnife;
import common.ramlabs.namespace.base.BaseFragment;
import oximeter.ramLabs.namespace.R;
import oximeter.ramLabs.namespace.interfaces.presenters.PermissionsDisclaimerPresenter;
import oximeter.ramLabs.namespace.interfaces.views.MainView;
import oximeter.ramLabs.namespace.interfaces.views.PermissionsDisclaimerView;
import oximeter.ramLabs.namespace.presenters.PermissionsDisclaimerPresenterImpl;

/**
 * A simple {@link Fragment} subclass.
 */
public class PermissionsDisclaimerFragment extends BaseFragment implements PermissionsDisclaimerView {

    @Bind(R.id.btnContinue)
    Button btnContinue;

    PermissionsDisclaimerPresenter presenter;

    public PermissionsDisclaimerFragment() {
        // Required empty public constructor
    }

    public static PermissionsDisclaimerFragment newInstance() {
        PermissionsDisclaimerFragment fragment = new PermissionsDisclaimerFragment();
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        presenter = new PermissionsDisclaimerPresenterImpl(this, ((MainView) getActivity()).getPresenter());
        super.initializePresenter(presenter);
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_permissions_disclaimer, container, false);
        ButterKnife.bind(this, view);

        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                presenter.onContinueClick();
            }
        });

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        ButterKnife.unbind(this);
    }
}
