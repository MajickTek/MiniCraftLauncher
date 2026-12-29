package com.mt.minilauncher.util;

import java.io.IOException;
import java.util.Objects;

@FunctionalInterface
public interface CheckedPredicate<T> {
    boolean test(T t) throws IOException;

    default CheckedPredicate<T> and(CheckedPredicate<? super T> other) {
        Objects.requireNonNull(other);
        return t -> test(t) && other.test(t);
    }
    
    default CheckedPredicate<T> or(CheckedPredicate<? super T> other) {
        Objects.requireNonNull(other);
        return t -> test(t) || other.test(t);
    }
    
    default CheckedPredicate<T> negate() {
        return t -> !test(t);
    }

    static <T> CheckedPredicate<T> isEqual(Object targetRef) {
        return (null == targetRef) ? Objects::isNull : t -> targetRef.equals(t);
    }

    @SuppressWarnings("unchecked")
    static <T> CheckedPredicate<T> not(CheckedPredicate<? super T> target) {
        Objects.requireNonNull(target);
        return (CheckedPredicate<T>) target.negate();
    }
}
