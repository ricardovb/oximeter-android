package oximeter.ramLabs.namespace.interfaces.views;

import android.graphics.Bitmap;

import common.ramlabs.namespace.base.interfaces.views.IBaseFragment;

public interface OximeterView extends IBaseFragment {

    void setAltitude(int altitude);

    void setLocationText(String locationText);

    void showComment(int altitude, int o2color);

    void setPercent(float o2Percent, int o2color);

    void setBoilPoint(float boilPoint);

    void setOximeterBitmap(Bitmap bmp);

    float getOximeterBitmapWidth();

    void showShare(String path);
}
