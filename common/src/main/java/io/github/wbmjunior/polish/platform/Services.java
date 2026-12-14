package io.github.wbmjunior.polish.platform;

import java.util.ServiceLoader;

public final class Services {
    public static final Platform PLATFORM = ServiceLoader.load(Platform.class, Services.class.getClassLoader())
            .findFirst().orElseThrow(() -> new IllegalStateException("No Polish Platform for this loader"));

    private Services() {}
}
