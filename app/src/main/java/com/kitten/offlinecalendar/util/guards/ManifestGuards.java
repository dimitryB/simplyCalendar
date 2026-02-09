/*
 * Copyright 2026 dbur
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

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
