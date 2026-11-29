package oximeter.ramLabs.namespace.views.adapters;

import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

import common.ramlabs.namespace.base.adapters.BaseAdapterOnItemClickListener;
import oximeter.ramLabs.namespace.R;
import oximeter.ramLabs.namespace.domain.PointOfInterest;

public class PoiListAdapter extends RecyclerView.Adapter<PoiViewHolder> {

    private List<PointOfInterest> items;

    public PoiListAdapter() {
        this.items = new ArrayList<>();
    }

    private BaseAdapterOnItemClickListener onItemClickListener;

    public void setCardItems(List<PointOfInterest> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(BaseAdapterOnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @Override
    public PoiViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {

        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.peak_row, viewGroup, false);

        return new PoiViewHolder(v, onItemClickListener);
    }

    @Override
    public void onBindViewHolder(PoiViewHolder holder, int position) {
        holder.fill(items.get(position));
    }
}
