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

package com.kitten.offlinecalendar.manifest;

import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.file.Files;

public class ManifestPermissionTest {
    @Test
    public void manifestHasNoNetworkPermissions() throws Exception {
        File manifest = new File("src/main/AndroidManifest.xml");
        String xml = new String(Files.readAllBytes(manifest.toPath()), Charset.forName("UTF-8"));

        Assert.assertFalse(xml.contains("android.permission.INTERNET"));
        Assert.assertFalse(xml.contains("android.permission.ACCESS_NETWORK_STATE"));
        Assert.assertFalse(xml.contains("android.permission.READ_EXTERNAL_STORAGE"));
        Assert.assertFalse(xml.contains("android.permission.WRITE_EXTERNAL_STORAGE"));
    }
}
