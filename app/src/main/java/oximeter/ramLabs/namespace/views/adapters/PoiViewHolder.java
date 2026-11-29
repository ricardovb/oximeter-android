package oximeter.ramLabs.namespace.views.adapters;

import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import butterknife.Bind;
import butterknife.ButterKnife;
import common.ramlabs.namespace.base.adapters.BaseAdapterOnItemClickListener;
import common.ramlabs.namespace.utils.Log;
import oximeter.ramLabs.namespace.R;
import oximeter.ramLabs.namespace.domain.PointOfInterest;

public class PoiViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {


    @Bind(R.id.cardArea)
    RelativeLayout cardArea;
    @Bind(R.id.toptext)
    TextView toptext;

    private BaseAdapterOnItemClickListener onItemClickListener;

    public PoiViewHolder(View v, BaseAdapterOnItemClickListener onItemClickListener) {
        super(v);
        ButterKnife.bind(this, v);
        this.onItemClickListener = onItemClickListener;

        cardArea.setOnClickListener(this);
    }

    public void fill(PointOfInterest poi){
        toptext.setText(poi.GetName());
    }

    @Override
    public void onClick(View view) {
        try {
            onItemClickListener.onItemClick(view, this, getAdapterPosition());
        } catch (Exception e) {
            Log.e("[onClick]: did you forget setting CardAdapterOnItemClickListener? ", e);
        }
    }
}
