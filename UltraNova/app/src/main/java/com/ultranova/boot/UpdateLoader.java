package com.ultranova.boot;

import android.app.AppComponentFactory;
import android.content.pm.ApplicationInfo;
import dalvik.system.DexClassLoader;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;

/** Runs before any app code: takes every com.ultranova class from the installed update, if there is one. */
public class UpdateLoader extends AppComponentFactory {
    @Override
    public ClassLoader instantiateClassLoader(ClassLoader base, ApplicationInfo info) {
        try {
            File dir = new File(info.dataDir, "code_cache");
            File active = new File(dir, "active");
            if (!active.exists()) return base;
            File booting = new File(dir, "booting");
            if (booting.exists()) { // the last start with this update never finished: drop it
                active.delete();
                booting.delete();
                return base;
            }
            String version;
            try (BufferedReader in = new BufferedReader(new FileReader(active))) {
                version = in.readLine().trim();
            }
            File apk = new File(dir, "module-" + version + ".apk");
            if (!apk.exists()) return base;
            booting.createNewFile(); // MainActivity removes it once the app is up
            return new DexClassLoader(apk.getAbsolutePath(), null, null, base) {
                @Override
                protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                    if (name.startsWith("com.ultranova.") && !name.startsWith("com.ultranova.boot.")) {
                        Class<?> c = findLoadedClass(name);
                        if (c != null) return c;
                        try { return findClass(name); } catch (ClassNotFoundException e) { /* not in the update */ }
                    }
                    return super.loadClass(name, resolve);
                }
            };
        } catch (Throwable e) {
            return base;
        }
    }
}
