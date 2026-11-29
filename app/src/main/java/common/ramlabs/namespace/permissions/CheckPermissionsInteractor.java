package common.ramlabs.namespace.permissions;

import android.content.Context;

import com.karumi.dexter.listener.single.PermissionListener;

public interface CheckPermissionsInteractor {

    boolean hasPendingPermissionRequests();

    void checkPermission(String permission, PermissionListener callback);

    void checkAppPermissions(PermissionListener callback, final String... permisions);

    boolean isPermissionGranted (String permission, Context context);
}
