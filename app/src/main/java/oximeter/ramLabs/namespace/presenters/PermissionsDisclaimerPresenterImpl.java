package oximeter.ramLabs.namespace.presenters;

import common.ramlabs.namespace.base.BasePresenterImpl;
import oximeter.ramLabs.namespace.interfaces.presenters.MainPresenter;
import oximeter.ramLabs.namespace.interfaces.presenters.PermissionsDisclaimerPresenter;
import oximeter.ramLabs.namespace.interfaces.views.PermissionsDisclaimerView;

public class PermissionsDisclaimerPresenterImpl extends BasePresenterImpl implements PermissionsDisclaimerPresenter{

    MainPresenter mainPresenter;

    public PermissionsDisclaimerPresenterImpl(PermissionsDisclaimerView view, MainPresenter mainPresenter) {
        super(view);
        this.mainPresenter = mainPresenter;
    }

    @Override
    public void onContinueClick() {
        mainPresenter.onPermisionDisclaimerContinueClick();
    }
}
