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
