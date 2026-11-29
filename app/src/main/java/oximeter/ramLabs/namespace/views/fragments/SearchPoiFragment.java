package oximeter.ramLabs.namespace.views.fragments;


import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;

import java.util.List;

import butterknife.Bind;
import butterknife.ButterKnife;
import common.ramlabs.namespace.base.BaseFragment;
import common.ramlabs.namespace.base.adapters.BaseAdapterOnItemClickListener;
import common.ramlabs.namespace.utils.AndroidUtils;
import oximeter.ramLabs.namespace.R;
import oximeter.ramLabs.namespace.domain.PointOfInterest;
import oximeter.ramLabs.namespace.interfaces.presenters.SearchPoiPresenter;
import oximeter.ramLabs.namespace.interfaces.views.MainView;
import oximeter.ramLabs.namespace.interfaces.views.SearchPoiView;
import oximeter.ramLabs.namespace.presenters.SearchPoiPresenterImpl;
import oximeter.ramLabs.namespace.views.adapters.PoiListAdapter;

public class SearchPoiFragment extends BaseFragment implements SearchPoiView, BaseAdapterOnItemClickListener {

    SearchPoiPresenter presenter;
    @Bind(R.id.search_text)
    EditText searchText;
    @Bind(R.id.btnSearch)
    Button btnSearch;
    @Bind(R.id.list)
    RecyclerView list;

    PoiListAdapter adapter;
    @Bind(R.id.progressBar)
    ProgressBar progressBar;
    @Bind(R.id.powereByWSRel)
    RelativeLayout powereByWSRel;

    public SearchPoiFragment() {
        // Required empty public constructor
    }

    public static SearchPoiFragment newInstance() {
        SearchPoiFragment fragment = new SearchPoiFragment();
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        presenter = new SearchPoiPresenterImpl(this, ((MainView) getActivity()).getPresenter());
        super.initializePresenter(presenter);
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_searchpoi, container, false);
        ButterKnife.bind(this, view);

        initRecyclerView();
        initAdapter();

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AndroidUtils.hideKeyboard(getContext(), searchText);
                presenter.onSearchClick(searchText.getText().toString());
            }
        });


        powereByWSRel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                presenter.onWorldSummitsClick();
            }
        });
        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        ButterKnife.unbind(this);
    }

    private void initRecyclerView() {
        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getContext());
        list.setLayoutManager(mLayoutManager);
    }

    private void initAdapter() {
        adapter = new PoiListAdapter();
        adapter.setOnItemClickListener(this);
        list.setAdapter(adapter);
    }

    @Override
    public void refreshAdapter(List<PointOfInterest> data) {
        adapter.setCardItems(data);
    }

    @Override
    public void showProgress() {
        progressBar.setVisibility(View.VISIBLE);
        list.setVisibility(View.GONE);
    }

    @Override
    public void hideProgress() {
        progressBar.setVisibility(View.GONE);
        list.setVisibility(View.VISIBLE);
    }

    @Override
    public void onItemClick(View view, Object viewholder, int position) {
        switch (view.getId()) {
            case R.id.cardArea:
                presenter.onPoiClicked(position);
                break;
            default:
                break;
        }
    }
}
