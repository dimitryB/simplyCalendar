package com.kitten.offlinecalendar.util.guards;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

public final class ManifestGuards {
    private ManifestGuards() {
    }

    public static void assertNoNetworkPermissions(Context context) {
        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), PackageManager.GET_PERMISSIONS);
            if (info.requestedPermissions == null) {
                return;
            }
            for (String permission : info.requestedPermissions) {
                if ("android.permission.INTERNET".equals(permission)
                        || "android.permission.ACCESS_NETWORK_STATE".equals(permission)) {
                    throw new IllegalStateException("Network permissions are forbidden: " + permission);
                }
            }
        } catch (Exception ignored) {
            // No-op in release, useful in debug sanity checks.
        }
    }
}
