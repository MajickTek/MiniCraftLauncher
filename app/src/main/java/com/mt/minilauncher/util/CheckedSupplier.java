package com.mt.minilauncher.util;

import java.io.IOException;

@FunctionalInterface
public interface CheckedSupplier<T> {

    T get() throws IOException;

}
