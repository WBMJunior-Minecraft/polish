package io.github.wbmjunior.clarity.platform;

import java.util.ServiceLoader;

public final class Services {
    public static final Platform PLATFORM = ServiceLoader.load(Platform.class, Services.class.getClassLoader())
            .findFirst().orElseThrow(() -> new IllegalStateException("No Clarity Platform for this loader"));

    private Services() {}
}
