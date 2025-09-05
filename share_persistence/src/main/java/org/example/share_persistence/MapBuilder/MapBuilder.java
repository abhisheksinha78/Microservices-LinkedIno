package org.example.share_persistence.MapBuilder;

import java.util.HashMap;
import java.util.Map;

public class MapBuilder<K,T> {

    public static <K, V> Map<K, V> of(K key, V value) {
        Map<K, V> map = new HashMap<>();
        map.put(key, value);
        return map;
    }

    public static <k, v> Map<k, v> of(Map<k, v> map) {
        Map<k, v> finalmap = new HashMap<>();
        for (Map.Entry<k, v> entry : map.entrySet()) {
            finalmap.put(entry.getKey(), entry.getValue());

        }
        return finalmap;
    }
}