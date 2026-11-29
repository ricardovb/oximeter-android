package common.ramlabs.namespace.base.adapters;

import android.view.View;

public interface BaseAdapterOnItemClickListener<T> {
    void onItemClick(View view, T viewholder, int position);
}
